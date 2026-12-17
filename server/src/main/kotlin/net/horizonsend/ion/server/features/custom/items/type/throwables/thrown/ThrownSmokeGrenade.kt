package net.horizonsend.ion.server.features.custom.items.type.throwables.thrown

import net.horizonsend.ion.server.configuration.ConfigurationFiles
import net.horizonsend.ion.server.features.custom.items.type.throwables.ThrownCustomItem
import org.bukkit.Particle
import org.bukkit.block.Block
import org.bukkit.entity.Entity
import org.bukkit.entity.Item

class ThrownSmokeGrenade(
	item: Item,
	maxTicks: Int,
	damageSource: Entity?,
) : ThrownCustomItem(item, maxTicks, damageSource, ConfigurationFiles.pvpBalancing().throwables::smokeGrenade) {
	private var isExploding = false

	override fun onImpact(hitBlock: Block) {
		super.onImpact(hitBlock)

		onExplode()
	}

	override fun onExplode() {
		if (isExploding) return
		isExploding = true

		val cloud = ConfigurationFiles.pvpBalancing().throwables.smokeCloud
		val smokeLocation = location.add(0.0, cloud.heightOffset, 0.0)
		cancel()

		world.spawnParticle(
			Particle.CAMPFIRE_SIGNAL_SMOKE,
			smokeLocation,
			cloud.particleCount,
			cloud.horizontalSpread,
			cloud.verticalSpread,
			cloud.horizontalSpread,
			cloud.particleSpeed,
			null,
			true,
		)
	}
}
