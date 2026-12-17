package net.horizonsend.ion.server.features.custom.items.type.throwables.thrown

import net.horizonsend.ion.server.IonServer
import net.horizonsend.ion.server.configuration.ConfigurationFiles
import net.horizonsend.ion.server.configuration.PVPBalancingConfiguration.Throwables.ThrowableBalancing
import net.horizonsend.ion.server.core.registration.keys.CustomItemKeys.DETONATOR
import net.horizonsend.ion.server.features.custom.items.type.throwables.ThrownCustomItem
import net.horizonsend.ion.server.features.starship.damager.addToDamagers
import net.horizonsend.ion.server.features.starship.damager.damager
import net.horizonsend.ion.server.features.world.IonWorld.Companion.hasFlag
import net.horizonsend.ion.server.features.world.WorldFlag
import net.horizonsend.ion.server.listener.misc.ProtectionListener
import net.horizonsend.ion.server.miscellaneous.utils.Tasks
import net.horizonsend.ion.server.miscellaneous.utils.regeneratingBlockChange
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.entity.Damageable
import org.bukkit.entity.Entity
import org.bukkit.entity.Item
import java.util.function.Supplier

class ThrownDetonator(
	item: Item,
	maxTicks: Int,
	damageSource: Entity?,
	balancingSupplier: Supplier<ThrowableBalancing>,
	private val damagesTerrain: Boolean = false,
) : ThrownCustomItem(item, maxTicks, damageSource, balancingSupplier) {
	private val effects get() = ConfigurationFiles.pvpBalancing().throwables.detonatorEffects
	var isExploding = false

	override fun onImpact(hitBlock: Block) {
		super.onImpact(hitBlock)

		onExplode()
	}

	override fun onExplode() {
		if (isExploding) return
		isExploding = true

		var explosionTicks = 0
		Tasks.bukkitRunnable {
			if (item.isDead) return@bukkitRunnable cancel()
			if (hasImpacted || ticks >= maxOf(ticks, maxTicks - 10)) world.playSound(location, Sound.BLOCK_NOTE_BLOCK_BELL, 10f, 1.0f)
			explosionTicks++

			if (explosionTicks < effects.fuseTicks) return@bukkitRunnable

			doExplosion()
			this.cancel()
		}.runTaskTimer(IonServer, 0L, 1L)
	}

	private fun doExplosion() {
		val location = location
		item.remove()

		val block = location.block
		if (damagesTerrain) {
			if (!damageTerrain(block)) return
		} else {
			if (ProtectionListener.isProtectedCity(location) && !world.hasFlag(WorldFlag.ARENA)) return
			world.createExplosion(location, effects.explosionPower, false, false, item)
			world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 10f, 0.5f)
		}

		damageSource?.damager()?.let {
			addToDamagers(
				world,
				block,
				it
			) { starship ->
				starship.lastWeaponName = DETONATOR.getValue().displayName
			}
		}

		world.getNearbyEntities(location, balancing.damageRadius, balancing.damageRadius, balancing.damageRadius)
			.map { it as? Damageable }
			.forEach { it?.damage(balancing.damage / it.location.distance(location), damageSource) }
	}

	private fun damageTerrain(block: Block): Boolean {
		val blocks = mutableListOf<Block>()

		for (x in -2..2) {
			for (y in -2..2) {
				for (z in -2..2) {
					val toExplode = block.getRelative(BlockFace.EAST, x)
						.getRelative(BlockFace.UP, y)
						.getRelative(BlockFace.SOUTH, z)

					if (toExplode.type != Material.AIR && toExplode.type != Material.BEDROCK) {
						blocks.add(toExplode)
					}
				}
			}
		}

		val event = regeneratingBlockChange(item, block, blocks, 0.123f, true)
		val called = event.callEvent()

		if (!called && !world.hasFlag(WorldFlag.ARENA)) return false

		blocks.forEach { it.setType(Material.AIR, false) }
		return true
	}
}
