package net.horizonsend.ion.server.features.custom.items.type.weapon

import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers
import net.horizonsend.ion.common.extensions.alert
import net.horizonsend.ion.common.utils.text.template
import net.horizonsend.ion.server.configuration.PVPBalancingConfiguration.EnergyWeapons.RangedItemBalancing
import net.horizonsend.ion.server.core.registration.IonRegistryKey
import net.horizonsend.ion.server.core.registration.keys.CustomItemKeys
import net.horizonsend.ion.server.core.registration.registries.CustomItemRegistry.Companion.customItem
import net.horizonsend.ion.server.features.custom.items.CustomItem
import net.horizonsend.ion.server.features.custom.items.component.AmmunitionStorage
import net.horizonsend.ion.server.features.custom.items.component.CustomComponentTypes
import net.horizonsend.ion.server.features.custom.items.component.CustomItemComponentManager
import net.horizonsend.ion.server.features.custom.items.component.Listener.Companion.playerSwapHandsListener
import net.horizonsend.ion.server.features.custom.items.component.Listener.Companion.rightClickListener
import net.horizonsend.ion.server.features.custom.items.component.MagazineType
import net.horizonsend.ion.server.features.custom.items.type.weapon.blaster.Magazine
import net.horizonsend.ion.server.features.custom.items.util.ItemFactory
import net.horizonsend.ion.server.features.world.IonWorld.Companion.hasFlag
import net.horizonsend.ion.server.features.world.IonWorld.Companion.ion
import net.horizonsend.ion.server.features.world.WorldFlag
import net.horizonsend.ion.server.miscellaneous.utils.Tasks
import net.horizonsend.ion.server.miscellaneous.utils.updateData
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.key.Key.key
import net.kyori.adventure.sound.Sound.Source.PLAYER
import net.kyori.adventure.sound.Sound.sound
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor.RED
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.function.Supplier
@Suppress("UnstableApiUsage")
abstract class MagazineWeapon<T : RangedItemBalancing>(
	key: IonRegistryKey<CustomItem, out CustomItem>,
	displayName: Component,
	itemFactory: ItemFactory,
	private val balancingSupplier: Supplier<T>
) : CustomItem(
	key,
	displayName,
	itemFactory,
) {
	val balancing get() = balancingSupplier.get()

	val ammoComponent = AmmunitionStorage(balancingSupplier, balancing.consumesAmmo)
	val magazineComponent = MagazineType(balancingSupplier, CustomItemKeys[balancing.magazineIdentifier] ?: error("No custom item type ${balancing.magazineIdentifier}"))

	override fun decorateItemStack(base: ItemStack) {
		// Clear base item attributes
		base.updateData(DataComponentTypes.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.itemAttributes().build())
		ammoComponent.setAmmo(base, this, balancing.capacity)
	}

	override val customComponents: CustomItemComponentManager = CustomItemComponentManager(serializationManager).apply {
		addComponent(CustomComponentTypes.AMMUNITION_STORAGE, ammoComponent)
		if (balancing.consumesAmmo) addComponent(CustomComponentTypes.MAGAZINE_TYPE, magazineComponent)

		addComponent(CustomComponentTypes.LISTENER_PLAYER_INTERACT, rightClickListener(this@MagazineWeapon) { event, _, item -> fire(event.player, item) })
		addComponent(CustomComponentTypes.LISTENER_PLAYER_SWAP_HANDS, playerSwapHandsListener(this@MagazineWeapon) { event, _, item -> reload(event.player, item) })
	}

	open fun fire(shooter: LivingEntity, blasterItem: ItemStack) {
		if (shooter is Player && shooter.hasCooldown(blasterItem)) return
		val shot = prepareShot(shooter) ?: return
		if (shooter is Player && !checkAndDecrementAmmo(blasterItem, shooter)) return reload(shooter, blasterItem)

		val soundOrigin = shooter.location

		// Shoot sound
		soundOrigin.world.players.forEach { player ->
			var distanceFactor = balancing.soundRange
			var volumeFactor = 1.0
			var pitchFactor = 1.0

			// No sounds in space (somewhat)
			if (shooter.world.ion.hasFlag(WorldFlag.SPACE_WORLD)) {
				distanceFactor *= 0.5
				volumeFactor *= 0.25
				pitchFactor *= 0.5
			}

			// Sound is unmodified if players within 0.5*range distance of shooter
			// Modify sound until fully inaudible at 2.0*range distance of shooter
			if (player.location.distance(soundOrigin) >= distanceFactor * 0.5 && player.location.distance(soundOrigin) < distanceFactor * 2) {
				volumeFactor *= (-1.0 / (2.0 * distanceFactor)) * player.location.distance(soundOrigin) + 1.25
				pitchFactor *= (-1.0 / (3.0 * distanceFactor)) * player.location.distance(soundOrigin) + 1.165
			}

			if (player.location.distance(soundOrigin) < distanceFactor * 2) {
				val modified = balancing.soundFire.copy(
					volume = volumeFactor.toFloat(),
					pitch = pitchFactor.toFloat()
				)

				player.playSound(modified.sound, soundOrigin.x, shooter.y, soundOrigin.z)
			}
		}

		shot()
	}

	protected abstract fun prepareShot(shooter: LivingEntity): (() -> Unit)?

	/**
	 * Returns whether the reload was successful
	 **/
	private fun checkAndDecrementAmmo(itemStack: ItemStack, livingEntity: LivingEntity): Boolean {
		val ammo = ammoComponent.getAmmo(itemStack)
		if (ammo == 0) {
			livingEntity.playSound(sound(key("horizonsend:blaster.dry_shoot"), PLAYER, 1.0f, 1.0f))
			return false
		}

		ammoComponent.setAmmo(itemStack, this, ammo - 1)

		(livingEntity as? Player)?.setCooldown(itemStack, (balancing.timeBetweenShots - 1).coerceAtLeast(0))
		sendActionBarAmmo(livingEntity, ammo - 1)

		return true
	}

	open fun reload(livingEntity: LivingEntity, blasterItem: ItemStack) {
		reload(livingEntity, blasterItem, ignoreCooldown = false)
	}

	protected fun reload(livingEntity: LivingEntity, blasterItem: ItemStack, ignoreCooldown: Boolean) {
		if (livingEntity !is Player) return // Player Only
		if (!ignoreCooldown && livingEntity.hasCooldown(blasterItem)) return

		val originalAmmo = ammoComponent.getAmmo(blasterItem)

		var ammo = originalAmmo
		if (ammo == balancing.capacity) return

		if (livingEntity.world.hasFlag(WorldFlag.ARENA) || !balancing.consumesAmmo) {
			ammo = balancing.capacity
		} else {
			for (magazineItem in livingEntity.inventory.filterNotNull()) {
				if (ammo >= balancing.capacity) break // Check if blaster magazine is full

				val magazineCustomItem = magazineItem.customItem ?: continue // To get magazine properties
				if (magazineCustomItem !is Magazine) continue // Just to smart cast

				if (magazineCustomItem.identifier != balancing.magazineIdentifier) continue // Only correct magazine

				val magazineAmmo = magazineCustomItem.getComponent(CustomComponentTypes.AMMUNITION_STORAGE).getAmmo(magazineItem)
				val amountToTake = (balancing.capacity - ammo).coerceAtMost(magazineAmmo)

				magazineCustomItem.getComponent(CustomComponentTypes.AMMUNITION_STORAGE).setAmmo(magazineItem, magazineCustomItem, magazineAmmo - amountToTake)

				ammo += amountToTake
			}
		}

		if (ammo - originalAmmo == 0) {
			livingEntity.playSound(sound(key("minecraft:item.bundle.drop_contents"), PLAYER, 5f, 2.00f))
			livingEntity.alert("Out of ammo!")
			return
		}

		livingEntity.setCooldown(blasterItem, this.balancing.reload)

		ammoComponent.setAmmo(blasterItem, this, ammo)

		if (ammo <= 0) livingEntity.playSound(sound(key("minecraft:block.iron_door.open"), PLAYER, 5f, 2.00f))
		sendActionBarAmmo(livingEntity, ammo)

		// Start reload
		livingEntity.world.playSound(balancing.soundReloadStart.sound, livingEntity)

		// Finish reload
		Tasks.syncDelay(this.balancing.reload.toLong()) {
			livingEntity.world.playSound(balancing.soundReloadFinish.sound, livingEntity)
		}
	}

	fun sendActionBarAmmo(audience: Audience, count: Int) {
		audience.sendActionBar(template(text("Ammo: {0} / {1}", RED), count.coerceIn(0, balancing.capacity), balancing.capacity))
	}
}
