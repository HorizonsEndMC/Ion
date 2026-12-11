package net.horizonsend.ion.server.features.starship.hyperspace

import net.horizonsend.ion.common.extensions.information
import net.horizonsend.ion.common.extensions.serverError
import net.horizonsend.ion.common.extensions.userError
import net.horizonsend.ion.common.extensions.userErrorAction
import net.horizonsend.ion.server.core.IonServerComponent
import net.horizonsend.ion.server.features.nations.DominionTerritoryBuffTypes
import net.horizonsend.ion.server.features.progression.achievements.Achievement
import net.horizonsend.ion.server.features.progression.achievements.rewardAchievement
import net.horizonsend.ion.server.features.space.Space
import net.horizonsend.ion.server.features.starship.Starship
import net.horizonsend.ion.server.features.starship.StarshipType
import net.horizonsend.ion.server.features.starship.active.ActiveControlledStarship
import net.horizonsend.ion.server.features.starship.active.ActiveStarship
import net.horizonsend.ion.server.features.starship.active.ActiveStarships
import net.horizonsend.ion.server.features.starship.control.controllers.player.PlayerController
import net.horizonsend.ion.server.features.starship.event.StarshipActivatedEvent
import net.horizonsend.ion.server.features.starship.event.StarshipDeactivatedEvent
import net.horizonsend.ion.server.features.starship.event.StarshipEnterHyperspaceEvent
import net.horizonsend.ion.server.features.starship.event.StarshipExitHyperspaceEvent
import net.horizonsend.ion.server.features.starship.event.StarshipPreExitHyperspaceEvent
import net.horizonsend.ion.server.features.starship.event.movement.StarshipMoveEvent
import net.horizonsend.ion.server.features.starship.event.movement.StarshipRotateEvent
import net.horizonsend.ion.server.features.starship.event.movement.StarshipTranslateEvent
import net.horizonsend.ion.server.features.starship.movement.StarshipTeleportation
import net.horizonsend.ion.server.features.starship.status_effects.StarshipStatusEffectTypes
import net.horizonsend.ion.server.features.starship.subsystem.misc.HyperdriveSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.JumpBeaconSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.JumpFieldGeneratorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.NavCompSubsystem
import net.horizonsend.ion.server.features.world.IonWorld.Companion.ion
import net.horizonsend.ion.server.features.world.WorldFlag
import net.horizonsend.ion.server.miscellaneous.playSoundInRadius
import net.horizonsend.ion.server.miscellaneous.utils.Tasks
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import kotlin.collections.set
import kotlin.math.log10

object Hyperspace : IonServerComponent() {
	private val warmupTasks = mutableMapOf<ActiveStarship, HyperspaceWarmup>()
	private val movementTasks = mutableMapOf<ActiveStarship, HyperspaceMovement>()

	fun isWarmingUp(starship: ActiveStarship) = warmupTasks.containsKey(starship)
	fun isMoving(starship: ActiveStarship) = movementTasks.containsKey(starship)
	fun getJumpDestination(starship: ActiveStarship) : Location? {
		return movementTasks[starship]?.dest
	}

	fun getHyperMatterAmount(starship: Starship): Int {
		val playerPilot = starship.playerPilot ?: return DEFAULT_HYPERMATTER_AMOUNT
		if (starship.hyperdrives.find {it.multiblock.chetheritePerInventory == 12} != null) return 12

		return /*if (SolarSieges.checkZoneBenefits(playerPilot)) 1 else */DEFAULT_HYPERMATTER_AMOUNT
	}

	private const val DEFAULT_HYPERMATTER_AMOUNT = 2
	const val INTER_SYSTEM_DISTANCE = 30000

	override fun onDisable() {
		movementTasks.forEach { (_, hyperspaceMovement) ->
			cancelJumpMovement(hyperspaceMovement)
		}
	}

	fun beginJumpWarmup(
		starship: ActiveStarship,
		hyperdrive: HyperdriveSubsystem?,
		x: Int,
		z: Int,
		destinationWorld: World,
		useFuel: Boolean,
		nullable: Boolean = false,
		beaconTarget: Player? = null
	) {
		if (starship.isInvulnerable) {
			starship.onlinePassengers.forEach {
				it.userErrorAction("You cannot jump while invulnerable!")
			}
			return
		}

		if (checkIsInterdicted(starship)) return

		if (starship.type == StarshipType.PLATFORM) {
			starship.onlinePassengers.forEach {
				it.userErrorAction("This ship type is not capable of moving.")
			}
			return
		}


		check(!isWarmingUp(starship)) { "Starship is already warming up!" }
		check(!isMoving(starship)) { "Starship is already moving in hyperspace" }
		val spaceWorld = starship.world
		check(spaceWorld.ion.hasFlag(WorldFlag.SPACE_WORLD )) { "${spaceWorld.name} is not a space world" }
		val hyperspaceWorld = getHyperspaceWorld(spaceWorld)
		checkNotNull(hyperspaceWorld) { "${spaceWorld.name} does not have a hyperspace world" }

		if (hyperdrive != null) {
			check(hyperdrive.isIntact()) { "Hyperdrive @ ${hyperdrive.pos} damaged" }
			jumpWarmup(starship, hyperdrive, x, z, destinationWorld, useFuel, beaconTarget)
			return
		}

		check(nullable) {"Hyperdrive does not exist (invalid null state)"}
		jumpWarmup(starship = starship, hyperdrive = null, x = x, z = z, destinationWorld = destinationWorld, useFuel = useFuel, beaconTarget = beaconTarget)
	}

	fun checkIsInterdicted(starship: ActiveStarship): Boolean {
		val massShadows = MassShadows.find(
			starship.world,
			starship.centerOfMass.x.toDouble(),
			starship.centerOfMass.z.toDouble()
		)

		val warpDisruptStatusEffectList =
			starship.getAllActiveStatusEffectsFromType(StarshipStatusEffectTypes.WARP_DISRUPTED)
		if (massShadows != null || !warpDisruptStatusEffectList.isNullOrEmpty()) {
			var combinedWellStrength = 0.0

			// add well strength from gravity wells
			massShadows?.forEach { combinedWellStrength += it.wellStrength }

			// add well strength from disruptors
			if (!warpDisruptStatusEffectList.isNullOrEmpty()) {
				for (effect in warpDisruptStatusEffectList) {
					combinedWellStrength += effect.strength
				}
			}

			if (starship.balancing.jumpStrength <= combinedWellStrength) {
				starship.userError("Ship is within a strong Gravity Well, or it is disrupted! Jump cancelled")
				return true
			}
		}
		return false
	}

	private fun jumpWarmup(
		starship: ActiveStarship,
		hyperdrive: HyperdriveSubsystem?,
		x: Int,
		z: Int,
		destinationWorld: World,
		useFuel: Boolean,
		beaconTarget: Player? = null
	) {
		val dest = Location(destinationWorld, x.toDouble(), starship.centerOfMass.y.toDouble(), z.toDouble())

		var warmup = starship.balancing.warmupTime

		if (beaconTarget != null) warmup = (warmup * 0.25).toInt()

		warmupTasks[starship] = HyperspaceWarmup(starship, warmup, dest, hyperdrive, useFuel, beaconTarget)

		(starship.controller as? PlayerController)?.player?.rewardAchievement(Achievement.USE_HYPERSPACE)
	}


	fun cancelJumpWarmup(warmup: HyperspaceWarmup) {
		check(warmupTasks.remove(warmup.ship, warmup)) { "Warmup wasn't in the map!" }

		warmup.ship.information("Canceled Jump Warmup")
	}

	fun interruptWarmup(ship: ActiveControlledStarship){ // used only for AI
		val warmup = warmupTasks[ship] ?: return
		warmup.cancel()
	}

	fun completeJumpWarmup(warmup: HyperspaceWarmup) {
		val starship = warmup.ship
		val originWorld = starship.world

		check(warmupTasks.remove(starship, warmup)) { "Warmup wasn't in the map!" }
		warmup.cancel()

		val world = getHyperspaceWorld(starship.world)
		val x = starship.centerOfMass.x.toDouble()
		val y = starship.centerOfMass.y.toDouble()
		val z = starship.centerOfMass.z.toDouble()
		val loc = Location(world, x, y, z)

		starship.playSound(starship.balancing.shipSounds.enterHyperspace.sound)

		val mass = starship.mass
		val speed = (if (warmup.drive != null) calculateSpeed(warmup.drive.multiblock.hyperdriveClass, mass)
		else calculateSpeed(3, mass)) / 10

		StarshipTeleportation.teleportStarship(starship, loc).thenAccept { success ->
			if (!success) {
				return@thenAccept
			}

			val movement = HyperspaceMovement(starship, speed, originWorld, warmup.dest)
			movementTasks[starship] = movement
			// Happens after the teleport finishes
			Tasks.syncDelay(2L) {
				StarshipEnterHyperspaceEvent(starship, movement).callEvent()
				DominionTerritoryBuffTypes.doDominionTerritoryBeaconTax(starship, movement)
			}
		}
	}

	fun cancelJumpMovement(movement: HyperspaceMovement) {
		val starship = movement.ship

		check(movementTasks.remove(starship, movement)) { "Movement for starship ${starship.controller.name} wasn't in the map!" }

		if (!ActiveStarships.isActive(starship)) {
			return
		}

		val world = getRealspaceWorld(starship.world)

		if (world == null) {
			starship.serverError("Failed to exit hyperspace: Realspace world not found")
			return
		}

		val isInterSystemJump = movement.originWorld != movement.dest.world
		val exitX = if (isInterSystemJump) movement.originX else movement.x
		val exitZ = if (isInterSystemJump) movement.originZ else movement.z

		val event = StarshipPreExitHyperspaceEvent(ship = starship, successful = false, exitLocation = Location(world, exitX, starship.centerOfMass.y.toDouble(), exitZ))
		event.callEvent()

		starship.playSound(starship.balancing.shipSounds.exitHyperspace.sound)
		StarshipTeleportation.teleportStarship(starship = starship, destination = event.exitLocation) {
			Tasks.syncDelay(2L) {
				// Happens after the teleport finishes
				StarshipExitHyperspaceEvent(starship, movement).callEvent()
			}
		}
	}

	fun completeJumpMovement(movement: HyperspaceMovement) {
		val starship = movement.ship

		check(movementTasks.remove(starship, movement)) { "Movement for starship ${starship.controller.name} wasn't in the map!" }

		movement.cancel()

		starship.subsystems.forEach { it.handleJump(movement) }

		val event = StarshipPreExitHyperspaceEvent(ship = starship, successful = true, exitLocation = movement.dest)
		event.callEvent()

		starship.playSound(starship.balancing.shipSounds.exitHyperspace.sound)
		StarshipTeleportation.teleportStarship(starship = starship, destination = event.exitLocation) {
			Tasks.syncDelay(2L) {
				// Happens after the teleport finishes
				StarshipExitHyperspaceEvent(starship, movement).callEvent()
			}
		}
	}

	private fun calculateSpeed(hyperdriveClass: Int, mass: Double) =
		(1500.0 / (log10(mass) / maxOf(1, hyperdriveClass)) + 100).toInt()

	/** returns the highest tier hyperdrive, with fuel if possible, or null */
	fun findHyperdrive(starship: ActiveStarship): HyperdriveSubsystem? = starship.hyperdrives.asSequence()
		.filter { it.isIntact() }
		.sortedBy { it.multiblock.hyperdriveClass }
		.sortedBy { it.hasFuel() }
		.lastOrNull()

	fun findHyperdrive(starship: ActiveStarship, tier: Int): HyperdriveSubsystem? = starship.hyperdrives.asSequence()
		.filter { it.isIntact() }
		.filter { it.multiblock.hyperdriveClass == tier }
		.sortedBy { it.hasFuel() }
		.lastOrNull()

	/** returns the intact nav computer with the highest range, or null */
	fun findNavComp(starship: ActiveStarship): NavCompSubsystem? = starship.navComps.asSequence()
		.filter { it.isIntact() }
		.sortedBy { it.multiblock.baseRange }
		.lastOrNull()

	fun findJumpFieldGen(starship: ActiveStarship): JumpFieldGeneratorSubsystem? = starship.jumpFieldGenerators.asSequence()
		.filter { it.isIntact() }
		.lastOrNull()

	fun findJumpBeacon(starship: ActiveStarship): JumpBeaconSubsystem? = starship.jumpBeacons.asSequence()
		.filter { it.isIntact() }
		.lastOrNull()

	fun isHyperspaceWorld(world: World): Boolean = world.name.endsWith("_hyperspace", ignoreCase = true)

	fun getHyperspaceWorld(world: World): World? =
		if (!isHyperspaceWorld(world)) {
			Bukkit.getWorld(world.name + "_hyperspace")
		} else {
			null
		}

	fun getRealspaceWorld(world: World): World? =
		if (isHyperspaceWorld(world)) {
			Bukkit.getWorld(world.name.removeSuffix("_hyperspace"))
		} else {
			null
		}

	@EventHandler
	fun onStarshipActivated(event: StarshipActivatedEvent) {
		val starship = event.starship
		val world = starship.world

		if (!isHyperspaceWorld(world)) {
			return
		}

		val realspaceWorld = getRealspaceWorld(world) ?: return

		val dest = starship.centerOfMass.toLocation(realspaceWorld)
		StarshipTeleportation.teleportStarship(starship, dest)
	}

	@EventHandler
	fun onStarshipDeactivated(event: StarshipDeactivatedEvent) {
		val starship = event.starship
		warmupTasks.remove(starship)?.cancel()
		movementTasks.remove(starship)?.cancel()
	}

	@EventHandler
	fun onStarshipMove(event: StarshipMoveEvent) {
		if (!isHyperspaceWorld(event.starship.world)) {
			return
		}


		if (event.movement.newWorld != null) {
			return
		}

		event.isCancelled = true
	}

	@EventHandler
	fun onStarshipTranslate(event: StarshipTranslateEvent) {
		onStarshipMove(event)
	}

	@EventHandler
	fun onStarshipRotate(event: StarshipRotateEvent) {
		onStarshipMove(event)
	}

	@EventHandler
	fun onStarshipEnterHyperspace(event: StarshipEnterHyperspaceEvent) {
		val starship = event.starship
		val origin = starship.centerOfMass.toLocation(starship.world)

		playSoundInRadius(origin, 2500.0, event.starship.balancing.shipSounds.enterHyperspace.sound)

		Space.getAllPlanets()
			.filter { it.location.toLocation(starship.world).distance(origin) < 2500 }
			.filter { it.spaceWorld == starship.world }
			.forEach {
				it.planetWorld?.playSound(event.starship.balancing.shipSounds.enterHyperspace.sound)
			}
	}

	@EventHandler
	fun onStarshipExitHyperspace(event: StarshipExitHyperspaceEvent) {
		val movement = event.movement
		playSoundInRadius(movement.dest, 2500.0, event.starship.balancing.shipSounds.exitHyperspace.sound)

		Space.getAllPlanets()
			.filter { it.location.toLocation(movement.dest.world).distance(movement.dest) < 2500 }
			.forEach {
				it.planetWorld?.playSound(event.starship.balancing.shipSounds.exitHyperspace.sound)
			}
	}

	fun getHyperspaceMovement(ship: ActiveControlledStarship): HyperspaceMovement? {
		return movementTasks[ship]
	}
}
