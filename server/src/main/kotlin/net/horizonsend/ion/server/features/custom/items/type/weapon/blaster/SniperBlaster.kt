package net.horizonsend.ion.server.features.custom.items.type.weapon.blaster

import net.horizonsend.ion.server.configuration.ConfigurationFiles
import net.horizonsend.ion.server.configuration.PVPBalancingConfiguration.EnergyWeapons.Singleshot
import net.horizonsend.ion.server.core.registration.IonRegistryKey
import net.horizonsend.ion.server.core.registration.registries.CustomItemRegistry.Companion.customItem
import net.horizonsend.ion.server.features.custom.items.CustomItem
import net.horizonsend.ion.server.features.custom.items.type.weapon.WeaponSlot
import net.horizonsend.ion.server.features.custom.items.util.ItemFactory
import net.horizonsend.ion.server.miscellaneous.registrations.persistence.NamespacedKeys
import net.kyori.adventure.text.Component
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.function.Supplier

class SniperBlaster(
	key: IonRegistryKey<CustomItem, out CustomItem>,
	displayName: Component,
	itemFactory: ItemFactory,
	balancingSupplier: Supplier<Singleshot>,
) : Blaster<Singleshot>(key, displayName, itemFactory, balancingSupplier, WeaponSlot.TERTIARY) {

	override fun fireProjectiles(livingEntity: LivingEntity) {
		super.fireProjectiles(livingEntity)
		if (livingEntity !is Player) return
		val duration = TimeUnit.MILLISECONDS.toNanos(movement.postShotSlowdownMillis)
		if (duration <= 0) return

		slowedUntil[livingEntity.uniqueId] = System.nanoTime() + duration
		updateMovement(livingEntity)
	}

	companion object {
		private val movement get() = ConfigurationFiles.pvpBalancing().energyWeapons.sniperMovement
		private val modifierKey = NamespacedKeys.key("sniper_movement_slowdown")
		private val slowedUntil = mutableMapOf<UUID, Long>()

		fun updateMovement(player: Player) {
			val attributes = player.getAttribute(Attribute.MOVEMENT_SPEED) ?: return
			val settings = movement
			val deadline = slowedUntil[player.uniqueId]
			val recovering = deadline != null && deadline - System.nanoTime() > 0
			if (deadline != null && !recovering) slowedUntil.remove(player.uniqueId)

			val multiplier = if (settings.groundedOnly && !player.isOnGround) {
				1.0
			} else {
				val holdingSniper = !settings.allowMovementWhileHeld && (
					player.inventory.itemInMainHand.customItem is SniperBlaster ||
						player.inventory.itemInOffHand.customItem is SniperBlaster
					)
				val heldSpeed = if (holdingSniper) settings.heldMovementSpeedMultiplier else 1.0
				val recoverySpeed = if (recovering) settings.postShotMovementSpeedMultiplier else 1.0
				minOf(heldSpeed, recoverySpeed).coerceIn(0.0, 1.0)
			}

			val current = attributes.getModifier(modifierKey)
			val amount = multiplier - 1.0
			if (current?.amount == amount || (current == null && amount == 0.0)) return
			if (current != null) attributes.removeModifier(current)
			if (amount != 0.0) {
				attributes.addTransientModifier(AttributeModifier(modifierKey, amount, AttributeModifier.Operation.MULTIPLY_SCALAR_1))
			}
		}

		fun clearMovementSlowdown(player: Player) {
			slowedUntil.remove(player.uniqueId)
			player.getAttribute(Attribute.MOVEMENT_SPEED)?.removeModifier(modifierKey)
		}
	}
}
