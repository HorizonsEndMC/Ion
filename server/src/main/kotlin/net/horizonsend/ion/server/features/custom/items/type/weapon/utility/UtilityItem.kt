package net.horizonsend.ion.server.features.custom.items.type.weapon.utility

import net.horizonsend.ion.server.configuration.PVPBalancingConfiguration.UtilityDeployers.Launcher
import net.horizonsend.ion.server.core.registration.IonRegistryKey
import net.horizonsend.ion.server.core.registration.keys.CustomItemKeys
import net.horizonsend.ion.server.features.custom.items.CustomItem
import net.horizonsend.ion.server.features.custom.items.type.weapon.MagazineWeapon
import net.horizonsend.ion.server.features.custom.items.type.weapon.WeaponSlot
import net.horizonsend.ion.server.features.custom.items.util.ItemFactory
import net.kyori.adventure.text.Component
import org.bukkit.entity.LivingEntity
import java.util.function.Supplier

class UtilityItem(
	key: IonRegistryKey<CustomItem, out CustomItem>,
	displayName: Component,
	itemFactory: ItemFactory,
	balancingSupplier: Supplier<Launcher>
) : MagazineWeapon<Launcher>(key, displayName, itemFactory, balancingSupplier) {
	override val weaponSlot = WeaponSlot.LAUNCHER

	private val projectileKey = when (val type = balancing.projectileType) {
		"smokeGrenade" -> CustomItemKeys.SMOKE_GRENADE
		"detonator" -> CustomItemKeys.DETONATOR
		else -> error("Unknown launcher projectile type: $type")
	}

	override fun prepareShot(shooter: LivingEntity): () -> Unit = { fireProjectiles(shooter) }

	private fun fireProjectiles(livingEntity: LivingEntity) {
		val origin = livingEntity.eyeLocation
		val velocity = origin.direction.multiply(balancing.speed)
		val payload = projectileKey.getValue()

		repeat(balancing.packetsPerShot) {
			payload.launchProjectile(origin, velocity, livingEntity)
		}
	}
}
