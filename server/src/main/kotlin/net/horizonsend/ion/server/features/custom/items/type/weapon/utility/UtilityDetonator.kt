package net.horizonsend.ion.server.features.custom.items.type.weapon.utility

import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.UseCooldown

import net.horizonsend.ion.server.configuration.PVPBalancingConfiguration.UtilityDeployers.RemoteExplosive
import net.horizonsend.ion.server.core.registration.IonRegistryKey
import net.horizonsend.ion.server.core.registration.keys.CustomItemKeys
import net.horizonsend.ion.server.features.custom.items.CustomItem
import net.horizonsend.ion.server.features.custom.items.type.weapon.MagazineWeapon
import net.horizonsend.ion.server.features.custom.items.util.ItemFactory
import net.horizonsend.ion.server.features.machine.AreaShields
import net.horizonsend.ion.server.features.starship.active.ActiveStarships
import net.horizonsend.ion.server.features.starship.damager.damager
import net.horizonsend.ion.server.features.starship.damager.event.ImpactStarshipEvent
import net.horizonsend.ion.server.features.starship.subsystem.shield.StarshipShields
import net.horizonsend.ion.server.listener.misc.ProtectionListener
import net.horizonsend.ion.server.miscellaneous.registrations.persistence.NamespacedKeys
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.loadChunkAsync
import net.kyori.adventure.text.Component
import org.bukkit.ExplosionResult
import org.bukkit.FluidCollisionMode
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.block.Block
import org.bukkit.damage.DamageSource
import org.bukkit.damage.DamageType
import org.bukkit.entity.ItemDisplay
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.entity.EntityExplodeEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import java.util.UUID
import java.util.function.Supplier
import kotlin.math.sqrt
@Suppress("Unstable API Usage")
class UtilityDetonator(
	key: IonRegistryKey<CustomItem, out CustomItem>,
	displayName: Component,
	itemFactory: ItemFactory,
	balancingSupplier: Supplier<RemoteExplosive>
) : MagazineWeapon<RemoteExplosive>(key, displayName, itemFactory, balancingSupplier) {
	private val chargeItem = when (val type = balancing.chargeType) {
		"breachingCharge" -> CustomItemKeys.LOADED_BREACHING_CHARGE
		else -> error("Unknown remote charge type: $type")
	}
	private val cooldown = UseCooldown.useCooldown(1f).cooldownGroup(NamespacedKeys.key("remote_detonator")).build()
	private val chargesByOwner = mutableMapOf<UUID, MutableList<ItemDisplay>>()

	override fun decorateItemStack(base: ItemStack) {
		super.decorateItemStack(base)
		ensureCooldownGroup(base)
	}

	override fun fire(shooter: LivingEntity, blasterItem: ItemStack) {
		ensureCooldownGroup(blasterItem)
		if (shooter is Player && shooter.hasCooldown(blasterItem)) return
		if (chargesByOwner[shooter.uniqueId].orEmpty().size >= balancing.capacity) {
			reload(shooter, blasterItem)
			return
		}

		clampAmmo(blasterItem)
		super.fire(shooter, blasterItem)
	}

	override fun prepareShot(shooter: LivingEntity): (() -> Unit)? {
		val hit = shooter.rayTraceBlocks(balancing.placementRange, FluidCollisionMode.NEVER) ?: return null
		val block = hit.hitBlock ?: return null
		val face = hit.hitBlockFace ?: return null
		val origin = block.location.toCenterLocation()
		if (ProtectionListener.isProtectedCity(origin)) return null

		val normal = face.direction
		// Keep the display origin inside the supporting hull block for passenger discovery.
		val surface = origin.add(normal.clone().multiply(0.49)).setDirection(normal)
		return { placeCharge(shooter, surface) }
	}

	private fun placeCharge(owner: LivingEntity, surface: Location) {
		val item = chargeItem.getValue()
		val display = surface.world.spawn(surface, ItemDisplay::class.java) {
			it.setItemStack(item.constructItemStack())
			it.customName(item.displayName)
			it.isPersistent = false
			it.persistentDataContainer.set(NamespacedKeys.BREACHING_CHARGE_DISPLAY, PersistentDataType.BOOLEAN, true)
		}
		chargesByOwner.getOrPut(owner.uniqueId) { mutableListOf() }.add(display)
	}

	override fun reload(livingEntity: LivingEntity, blasterItem: ItemStack) {
		if (livingEntity !is Player) return
		ensureCooldownGroup(blasterItem)
		clampAmmo(blasterItem)
		val charges = chargesByOwner.remove(livingEntity.uniqueId)
		charges?.forEach { detonate(it, livingEntity) }
		reload(livingEntity, blasterItem, ignoreCooldown = charges != null)
	}

	private fun ensureCooldownGroup(item: ItemStack) {
		if (item.getData(DataComponentTypes.USE_COOLDOWN) != cooldown) item.setData(DataComponentTypes.USE_COOLDOWN, cooldown)
	}

	private fun clampAmmo(item: ItemStack) {
		if (ammoComponent.getAmmo(item) > balancing.capacity) {
			ammoComponent.setAmmo(item, this, balancing.capacity)
		}
	}

	private fun detonate(display: ItemDisplay, owner: Player) {
		val location = display.location
		val world = location.world ?: return
		if (world.isChunkLoaded(location.blockX shr 4, location.blockZ shr 4)) {
			explode(display, location, owner)
		} else {
			loadChunkAsync(world, location) { explode(display, location, owner) }
		}
	}

	private fun explode(display: ItemDisplay, location: Location, owner: Player) {
		try {
			val origin = location.block
			if (ProtectionListener.isProtectedCity(location)) return

			val blocks = blastBlocks(origin)
			val world = origin.world
			val damager = owner.damager()
			val affectedShips = ActiveStarships.getInWorld(world).filter { ship ->
				ship != damager.starship && blocks.any { ship.contains(it.x, it.y, it.z) }
			}
			for (ship in affectedShips) {
				if (ImpactStarshipEvent(damager, ship).callEvent()) {
					ship.addDamager(damager)
					ship.lastWeaponName = chargeItem.getValue().displayName
				} else {
					blocks.removeAll { ship.contains(it.x, it.y, it.z) }
				}
			}

			val center = origin.location
			val blastPower = sqrt(blocks.maxOfOrNull { it.location.distanceSquared(center) } ?: 0.0)
			val event = EntityExplodeEvent(display, location, blocks, 0.123f, ExplosionResult.KEEP)
			AreaShields.bypassShieldEvents.add(event)
			try {
				StarshipShields.withExplosionPowerOverride(blastPower * balancing.shieldDamageMultiplier) {
					event.callEvent()
				}
			} finally {
				AreaShields.bypassShieldEvents.remove(event)
			}

			world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 10f, 0.5f)
			world.spawnParticle(Particle.EXPLOSION, location, 1)
			if (!event.isCancelled) {
				event.blockList().forEach { it.setType(Material.AIR, false) }
			}
			damagePlayers(location, owner)
		} finally {
			display.remove()
		}
	}

	private fun damagePlayers(location: Location, owner: Player) {
		val damage = balancing.playerDamage
		val radius = balancing.playerDamageRadius
		if (damage <= 0 || radius <= 0) return

		val source = DamageSource.builder(DamageType.PLAYER_EXPLOSION)
			.withCausingEntity(owner)
			.withDirectEntity(owner)
			.withDamageLocation(location)
			.build()
		for (player in location.world.getNearbyPlayers(location, radius)) {
			if (player.location.distanceSquared(location) <= radius * radius) player.damage(damage, source)
		}
	}

	private fun blastBlocks(origin: Block): MutableList<Block> {
		val blocks = mutableListOf<Block>()
		val radius = balancing.blockDamageRadius.coerceAtLeast(0)
		for (dx in -radius..radius) {
			for (dy in -radius..radius) {
				if (origin.y + dy !in origin.world.minHeight until origin.world.maxHeight) continue
				for (dz in -radius..radius) {
					val block = origin.getRelative(dx, dy, dz)
					val material = block.type
					if (!material.isAir && material.hardness >= 0 && !block.isLiquid) blocks.add(block)
				}
			}
		}
		return blocks
	}
}
