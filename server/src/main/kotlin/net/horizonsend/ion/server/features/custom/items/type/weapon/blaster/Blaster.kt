package net.horizonsend.ion.server.features.custom.items.type.weapon.blaster

import net.horizonsend.ion.common.database.cache.nations.NationCache
import net.horizonsend.ion.common.database.schema.misc.SLPlayer
import net.horizonsend.ion.common.utils.miscellaneous.randomDouble
import net.horizonsend.ion.server.configuration.PVPBalancingConfiguration.EnergyWeapons.Balancing
import net.horizonsend.ion.server.core.registration.IonRegistryKey
import net.horizonsend.ion.server.features.custom.items.CustomItem
import net.horizonsend.ion.server.features.custom.items.type.weapon.MagazineWeapon
import net.horizonsend.ion.server.features.custom.items.type.weapon.WeaponSlot
import net.horizonsend.ion.server.features.custom.items.util.ItemFactory
import net.kyori.adventure.text.Component
import org.bukkit.Color
import org.bukkit.Color.fromRGB
import org.bukkit.Particle.DUST
import org.bukkit.Particle.DustOptions
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import java.util.function.Supplier

open class Blaster<T : Balancing>(
	key: IonRegistryKey<CustomItem, out CustomItem>,
	displayName: Component,
	itemFactory: ItemFactory,
	balancingSupplier: Supplier<T>,
	override val weaponSlot: WeaponSlot? = null,
) : MagazineWeapon<T>(key, displayName, itemFactory, balancingSupplier) {
	override fun prepareShot(shooter: LivingEntity): () -> Unit = { fireProjectiles(shooter) }

	open fun fireProjectiles(livingEntity: LivingEntity) {
		val location = livingEntity.eyeLocation.clone()

		location.y -= 0.125

		if (balancing.shotDeviation > 0) {
			val offsetX = randomDouble(-1 * balancing.shotDeviation, balancing.shotDeviation)
			val offsetY = randomDouble(-1 * balancing.shotDeviation, balancing.shotDeviation)
			val offsetZ = randomDouble(-1 * balancing.shotDeviation, balancing.shotDeviation)

			location.direction = location.direction.clone().add(Vector(offsetX, offsetY, offsetZ)).normalize()
		}

		location.add(location.direction.clone().multiply(0.125))

		RayTracedParticleProjectile(
			location,
			livingEntity,
			balancing,
			DUST,
			balancing.explosiveShot,
			DustOptions(
				getParticleColor(livingEntity),
				balancing.particleSize
			),
			balancing.soundWhizz,
		).fire()
	}

	private fun getParticleColor(entity: LivingEntity): Color {
		if (entity !is Player) return Color.RED // Not Player
		SLPlayer[entity.uniqueId]?.nation?.let { return fromRGB(NationCache[it].color) } // Nation
		return Color.RED // Not Player
	}
}
