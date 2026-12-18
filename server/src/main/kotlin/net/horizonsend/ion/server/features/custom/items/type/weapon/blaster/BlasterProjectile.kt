package net.horizonsend.ion.server.features.custom.items.type.weapon.blaster

import net.horizonsend.ion.common.database.cache.nations.RelationCache
import net.horizonsend.ion.common.database.schema.misc.SLPlayer
import net.horizonsend.ion.common.database.schema.nations.NationRelation
import net.horizonsend.ion.common.extensions.alert
import net.horizonsend.ion.common.extensions.information
import net.horizonsend.ion.server.IonServer
import net.horizonsend.ion.server.configuration.PVPBalancingConfiguration.EnergyWeapons.ProjectileBalancing
import net.horizonsend.ion.server.configuration.starship.StarshipSounds
import net.horizonsend.ion.server.features.custom.items.type.tool.mods.armor.RocketBoostingMod.glideDisabledPlayers
import net.horizonsend.ion.server.features.starship.damager.addToDamagers
import net.horizonsend.ion.server.features.world.IonWorld.Companion.hasFlag
import net.horizonsend.ion.server.features.world.IonWorld.Companion.ion
import net.horizonsend.ion.server.features.world.WorldFlag
import net.horizonsend.ion.server.miscellaneous.utils.DamageEvent
import net.horizonsend.ion.server.miscellaneous.utils.Tasks
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.alongVector
import net.horizonsend.ion.server.miscellaneous.utils.get
import net.kyori.adventure.key.Key.key
import net.kyori.adventure.sound.Sound.Source
import net.kyori.adventure.sound.Sound.sound
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.FluidCollisionMode
import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.Particle.DustOptions
import org.bukkit.Sound
import org.bukkit.SoundCategory
import org.bukkit.damage.DamageType
import org.bukkit.entity.Damageable
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.entity.EntityDamageEvent.DamageCause
import org.bukkit.scheduler.BukkitRunnable
import kotlin.math.pow
import kotlin.math.roundToInt

class RayTracedParticleProjectile(
	val location: Location,
	val shooter: Entity?,
	val balancing: ProjectileBalancing,
	val particle: Particle,
	private val explosiveShot: Boolean,
	private val dustOptions: DustOptions?,
	private val soundWhizz: StarshipSounds.SoundInfo
) {
	var damage = balancing.damage

	private var directionVector = location.direction.clone().multiply(balancing.speed)
	var ticks: Int = 0
	private val hitEntities: MutableList<Entity> = mutableListOf()
	private val nearMissPlayers: MutableList<Player?> = mutableListOf(shooter as? Player)

	fun fire() {
		if (balancing.hitscan) {
			fireHitscan()
			return
		}

		object : BukkitRunnable() {
			override fun run() {
				if (tick())
					cancel()
			}
		}.runTaskTimer(IonServer, 0L, 1L)
	}


	fun tick(): Boolean {
		if (ticks * balancing.speed > balancing.range) return true // Out of range
		if (!location.isChunkLoaded) return true // Unloaded chunks

		for (loc in location.alongVector(directionVector, balancing.speed.roundToInt())) {
			location.world.spawnParticle(particle, loc, 1, 0.0, 0.0, 0.0, 0.0, dustOptions, true)
		}

		// 2 ray traces are used, one for flying, one for ground
		val rayTraceResult = location.world.rayTrace(
			location,
			location.direction.clone().multiply(balancing.speed).normalize(),
			location.world.viewDistance.toDouble(),
			FluidCollisionMode.NEVER,
			true,
			balancing.shotSize
		) { it != shooter && (it as? Player)?.isGliding != true }

		val flyingRayTraceResult = location.world.rayTrace(
			location,
			location.direction.clone().multiply(balancing.speed),
			location.world.viewDistance.toDouble(),
			FluidCollisionMode.NEVER,
			true,
			balancing.shotSize * 4
		) { it != shooter && (it as? Player)?.isGliding == true }

		// Block Check
		val hitBlock = rayTraceResult?.hitBlock
		if (hitBlock != null) {
			location.world.playSound(location, "horizonsend:blaster.impact.standard", 1f, 1f)
			location.world.playSound(location, hitBlock.blockSoundGroup.breakSound, SoundCategory.BLOCKS, .5f, 1f)

			if (explosiveShot)	{
				location.world.createExplosion(hitBlock.location, 4.0f)
				location.world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, .5f, 1.4f)

				if (shooter != null) {
					addToDamagers(
						location.world,
						hitBlock,
						shooter
					) {
						it.lastWeaponName = text("Blaster Cannon")
					}
				}
			}

			return true
		}

		// Entity Check
		val hitEntity = rayTraceResult?.hitEntity
		if (hitEntity != null && hitEntity is Damageable && hitEntity !in hitEntities) {
			val hitLocation = rayTraceResult.hitPosition.toLocation(hitEntity.world)
			val hitPosition = rayTraceResult.hitPosition
			var hasHeadshot = false

			if (explosiveShot) {
				location.world.createExplosion(hitEntity.location, balancing.explosionPower)
			}

			if (hitEntity is LivingEntity) {
				if (balancing.shouldBypassHitTicks) hitEntity.noDamageTicks = 0
				if (hitEntity !is Player) damage *= balancing.mobDamageMultiplier

				// Headshots
				if (balancing.shouldHeadshot && (hitEntity.eyeLocation.y - hitPosition.y) < (.3 * balancing.shotSize)) {
					hasHeadshot = true
					hitEntity.ionDamage(damage * 1.5, shooter)

					hitLocation.world.spawnParticle(Particle.CRIT, hitLocation, 10)
					shooter?.playSound(sound(key("horizonsend:blaster.hitmarker.standard"), Source.PLAYER, 20f, 0.5f))
					shooter?.sendActionBar(text("Headshot!", NamedTextColor.RED))
					if (!balancing.shouldPassThroughEntities) return true
				}
			}

			if (!hasHeadshot) {
				hitEntity.ionDamage(damage, shooter)
				shooter?.playSound(sound(key("horizonsend:blaster.hitmarker.standard"), Source.PLAYER, 10f, 1f))
				if (!balancing.shouldPassThroughEntities) return true
			}

			hitEntities.add(hitEntity)
		}

		// Flying Entity Check
		val flyingHitEntity = flyingRayTraceResult?.hitEntity
		if (flyingHitEntity != null && flyingHitEntity is Damageable) {
			flyingHitEntity.ionDamage(damage, shooter)

			if (flyingHitEntity is Player) disableRocketBoots(flyingHitEntity)

			shooter?.playSound(sound(key("horizonsend:blaster.hitmarker.standard"), Source.PLAYER, 10f, 1f))
			if (!balancing.shouldPassThroughEntities) return true
		}

		val distance = ticks * balancing.speed

		val newDamage = if (balancing.damageFalloffMultiplier == 0.0) { // Falloff of 0 reserved for a linear falloff
			(damage / -balancing.range) * (distance - balancing.range)
		} else {
			val a = (balancing.damageFalloffMultiplier / (damage + 1.0)).pow(1.0 / balancing.range)
			((damage + balancing.damageFalloffMultiplier) * a.pow(distance)) - balancing.damageFalloffMultiplier
		}

		damage = newDamage

		// Whizz sound
		val whizzDistance = 5
		location.world.players.forEach {
			if ((it !in nearMissPlayers) && (location.distance(it.location) < whizzDistance)) {
				var pitchFactor = 1.0f
				if (it.world.ion.hasFlag(WorldFlag.SPACE_WORLD)) pitchFactor = 0.5f

				it.playSound(soundWhizz.copy(pitch = pitchFactor).sound, location.x, location.y, location.z)
				nearMissPlayers.add(it)
			}
		}

		ticks += 1
		location.add(directionVector)

		return false
	}

	/** Disables the target's rocket boots (glide) for 3 seconds, unless they're an ally of the shooter outside an arena. */
	private fun disableRocketBoots(target: Player) {
		if (!glideDisabledPlayers.containsKey(target.uniqueId)) {
			Tasks.syncDelay(300) { // after 3 seconds
				target.information("Your rocket boots have rebooted.")
			}
		} // Send this first to prevent duplicate messages when shot multiple times

		val hitNation = SLPlayer[target.uniqueId]?.nation
		val shooterNation = (shooter as? Player)?.let { SLPlayer[it].nation }
		val isSameNation = shooterNation?.let { shootNation ->
			hitNation?.let { hitNation1 ->
				RelationCache[
					hitNation1, shootNation
				] >= NationRelation.Level.ALLY
			}
		} ?: false

		// Ignore nation if in arena
		if ((isSameNation && target.world.hasFlag(WorldFlag.ARENA)) || !isSameNation) {
			glideDisabledPlayers[target.uniqueId] =
				System.currentTimeMillis() + 15000
			target.alert("Taking fire! Rocket boots powering down!")
		}
	}

	@Suppress("UnstableApiUsage")
	private fun Damageable.ionDamage(damage: Double, damager: Entity?) {
		if (damager == null) return
		DamageEvent.doDamageEvent(
			damage,
			DamageCause.PROJECTILE,
			this,
			damager,
			DamageType.PLAYER_ATTACK,
			this.location,
			false,
			false
		)
	}

	private fun fireHitscan() {
		val origin = location.clone()
		val direction = origin.direction.normalize()
		val world = origin.world

		// 2 ray traces are used, one for flying, one for ground
		val groundResult = world.rayTrace(
			origin,
			direction,
			balancing.range,
			FluidCollisionMode.NEVER,
			true,
			balancing.shotSize
		) {
			it != shooter && it is Damageable && (it as? Player)?.isGliding != true
		}

		val flyingResult = world.rayTrace(
			origin,
			direction,
			balancing.range,
			FluidCollisionMode.NEVER,
			true,
			balancing.shotSize * 4
		) {
			it != shooter && it is Damageable && (it as? Player)?.isGliding == true
		}

		// Use whichever hit is closest so the tracer and damage match what the shot actually reached
		val originVec = origin.toVector()
		val result = listOfNotNull(groundResult, flyingResult)
			.minByOrNull { it.hitPosition.distanceSquared(originVec) }

		val endPosition = result?.hitPosition
			?: origin.toVector().add(
				direction.clone().multiply(balancing.range)
			)
		val tracerVector = endPosition.clone()
			.subtract(origin.toVector())

		val tracerDistance = tracerVector.length()

		for (loc in origin.alongVector(
			tracerVector,
			tracerDistance.roundToInt().coerceAtLeast(1)
		)) {
			world.spawnParticle(
				particle, loc, 1,
				0.0, 0.0, 0.0, 0.0,
				dustOptions, true
			)
		}
		val hitEntity = result?.hitEntity

		if (hitEntity is Damageable) {
			val hitPosition = result.hitPosition
			val hitLocation = hitPosition.toLocation(world)

			val distance = hitPosition.distance(origin.toVector())

			val effectiveRange = balancing.effectiveRange
			val falloffRange = balancing.range - effectiveRange
			val falloffDistance = (distance - effectiveRange).coerceAtLeast(0.0)

			var damage = balancing.damage

			if (distance > effectiveRange && falloffRange > 0.0) {
				damage = if (balancing.damageFalloffMultiplier == 0.0) {
					// Linear falloff
					(damage / -falloffRange) *
						(falloffDistance - falloffRange)
				} else {
					// Original exponential falloff
					val a = (balancing.damageFalloffMultiplier / (damage + 1.0))
						.pow(1.0 / falloffRange)

					((damage + balancing.damageFalloffMultiplier) *
						a.pow(falloffDistance)) - balancing.damageFalloffMultiplier
				}
			}

			damage = damage.coerceAtLeast(0.0)
			var hasHeadshot = false

			// Captured once so the predicate and the post-hit logic agree
			val isGliderHit = hitEntity is Player && hitEntity.isGliding

			if (hitEntity is LivingEntity) {
				if (balancing.shouldBypassHitTicks) {
					hitEntity.noDamageTicks = 0
				}

				if (hitEntity !is Player) {
					damage *= balancing.mobDamageMultiplier
				}

				// Headshot detection (gliders are skipped, matching the projectile flying path)
				if (!isGliderHit &&
					balancing.shouldHeadshot &&
					(hitEntity.eyeLocation.y - hitPosition.y) <
					(.3 * balancing.shotSize)
				) {
					hasHeadshot = true
					damage *= 1.5

					world.spawnParticle(
						Particle.CRIT, hitLocation, 10
					)

					shooter?.playSound(
						sound(
							key("horizonsend:blaster.hitmarker.standard"),
							Source.PLAYER, 20f, 0.5f
						)
					)

					shooter?.sendActionBar(
						text("Headshot!", NamedTextColor.RED)
					)
				}
			}

			hitEntity.ionDamage(damage, shooter)

			if (hitEntity is Player && isGliderHit) disableRocketBoots(hitEntity)

			if (!hasHeadshot) {
				shooter?.playSound(
					sound(
						key("horizonsend:blaster.hitmarker.standard"),
						Source.PLAYER, 10f, 1f
					)
				)
			}
		}

		val hitBlock = result?.hitBlock

		if (hitBlock != null) {
			world.playSound(
				endPosition.toLocation(world),
				"horizonsend:blaster.impact.standard",
				1f,
				1f
			)
		}
	}
}
