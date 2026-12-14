package net.horizonsend.ion.server.features.starship

import net.horizonsend.ion.common.database.cache.nations.RelationCache
import net.horizonsend.ion.common.database.schema.misc.PlayerSettings
import net.horizonsend.ion.common.database.schema.misc.SLPlayer
import net.horizonsend.ion.common.database.schema.nations.NationRelation
import net.horizonsend.ion.common.database.schema.starships.Blueprint
import net.horizonsend.ion.common.database.schema.starships.PlayerStarshipData
import net.horizonsend.ion.common.database.schema.starships.StarshipData
import net.horizonsend.ion.common.extensions.alert
import net.horizonsend.ion.common.extensions.alertSubtitle
import net.horizonsend.ion.common.extensions.information
import net.horizonsend.ion.common.extensions.success
import net.horizonsend.ion.common.extensions.successActionMessage
import net.horizonsend.ion.common.extensions.userError
import net.horizonsend.ion.common.extensions.userErrorAction
import net.horizonsend.ion.common.extensions.userErrorActionMessage
import net.horizonsend.ion.common.extensions.userErrorTitle
import net.horizonsend.ion.common.utils.configuration.redis
import net.horizonsend.ion.common.utils.text.plainText
import net.horizonsend.ion.server.core.IonServerComponent
import net.horizonsend.ion.server.features.ai.spawning.SpawningException
import net.horizonsend.ion.server.features.cache.PlayerCache
import net.horizonsend.ion.server.features.cache.PlayerSettingsCache.getSettingOrThrow
import net.horizonsend.ion.server.features.player.CombatTimer
import net.horizonsend.ion.server.features.progression.ShipKillXP
import net.horizonsend.ion.server.features.starship.active.ActiveControlledStarship
import net.horizonsend.ion.server.features.starship.active.ActiveStarships
import net.horizonsend.ion.server.features.starship.control.controllers.Controller
import net.horizonsend.ion.server.features.starship.control.controllers.NoOpController
import net.horizonsend.ion.server.features.starship.control.controllers.player.ActivePlayerController
import net.horizonsend.ion.server.features.starship.control.controllers.player.PlayerController
import net.horizonsend.ion.server.features.starship.control.controllers.player.UnpilotedController
import net.horizonsend.ion.server.features.starship.damager.PlayerDamager
import net.horizonsend.ion.server.features.starship.event.StarshipPilotEvent
import net.horizonsend.ion.server.features.starship.event.StarshipPilotedEvent
import net.horizonsend.ion.server.features.starship.event.StarshipReleaseEvent
import net.horizonsend.ion.server.features.starship.event.StarshipUnpilotEvent
import net.horizonsend.ion.server.features.starship.hyperspace.Hyperspace
import net.horizonsend.ion.server.features.starship.modules.StandardRewardsProvider
import net.horizonsend.ion.server.features.starship.subsystem.checklist.SupercapitalReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.LandingGearSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.MiningLaserSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.reactor.ReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.shield.ShieldSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.shield.StarshipShields
import net.horizonsend.ion.server.features.starship.subsystem.weapon.BalancedWeaponSubsystem
import net.horizonsend.ion.server.features.world.IonWorld.Companion.ion
import net.horizonsend.ion.server.features.world.WorldFlag
import net.horizonsend.ion.server.listener.misc.ProtectionListener
import net.horizonsend.ion.server.miscellaneous.playSoundInRadius
import net.horizonsend.ion.server.miscellaneous.utils.Tasks
import net.horizonsend.ion.server.miscellaneous.utils.actualType
import net.horizonsend.ion.server.miscellaneous.utils.bukkitWorld
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.Vec3i
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.blockKeyX
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.blockKeyY
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.blockKeyZ
import net.horizonsend.ion.server.miscellaneous.utils.createData
import net.horizonsend.ion.server.miscellaneous.utils.getBlockIfLoaded
import net.horizonsend.ion.server.miscellaneous.utils.isPilot
import net.horizonsend.ion.server.miscellaneous.utils.listen
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.bukkit.World
import org.bukkit.block.Sign
import org.bukkit.block.data.BlockData
import org.bukkit.boss.BarColor
import org.bukkit.boss.BarStyle
import org.bukkit.boss.BossBar
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.Locale
import java.util.UUID

object PilotedStarships : IonServerComponent() {
	internal val map = mutableMapOf<Controller, ActiveControlledStarship>()

	private const val RELEASE_VERIFICATION_TIMEOUT_MILLIS = 5_000L
	private val releaseVerifications = mutableMapOf<UUID, PendingReleaseVerification>()

	private data class PendingReleaseVerification(
		val starship: ActiveControlledStarship,
		val expiresAt: Long
	)

	override fun onEnable() {
		listen<PlayerQuitEvent> { event ->
			releaseVerifications.remove(event.player.uniqueId)

			val loc = Vec3i(event.player.location)
			val controller = ActiveStarships.findByPilot(event.player)?.controller ?: return@listen

			val starship = map[controller] ?: return@listen
			unpilot(starship) // release the player's starship if they are piloting one

			starship.pilotDisconnectLocation = loc
		}

		listen<PlayerJoinEvent> { event ->
			val unpiloted = ActiveStarships.all().mapNotNull { it.controller as? UnpilotedController }

			if (unpiloted.isEmpty()) return@listen

			val starship = unpiloted.firstOrNull { it.player.uniqueId == event.player.uniqueId }?.starship ?: return@listen
			val loc = starship.pilotDisconnectLocation ?: return@listen

			log.info("${event.player.name} joined after disconnecting while piloting")
			event.player.teleport(loc.toLocation(starship.world).toCenterLocation().subtract(0.0, 0.5, 0.0))

			tryPilot(event.player, starship.data)

			starship.pilotDisconnectLocation = null

			event.player.success("Since you logged out while piloting, you were teleported back to your starship")
		}
	}

	fun pilot(starship: ActiveControlledStarship, controller: Controller, callback: (ActiveControlledStarship) -> Unit = {}) {
		Tasks.checkMainThread()

		check(!starship.isExploding)

		map[controller] = starship
		starship.setController(controller)

		setupPassengers(starship)

		setupShieldDisplayIndicators(starship)

		StarshipShields.updateShieldBars(starship)

		callback(starship)
	}

	fun pilot(starship: ActiveControlledStarship, player: Player) {
		ActiveStarships.findByPilot(player)?.controller?.let { check(!map.containsKey(it)) { "${player.name} is already piloting a starship" } }
		check(starship.isWithinHitbox(player)) { "${player.name} is not in their ship!" }
		removeFromCurrentlyRidingShip(player)

		pilot(starship, ActivePlayerController(player, starship)) { ship ->
			saveLoadshipData(ship, player)
			StarshipPilotedEvent(ship, player).callEvent()
		}
		log.info("${player.name} piloted ${starship.getDisplayNamePlain()} (${starship.initialBlockCount}) at ${starship.world.name}, ${starship.centerOfMass}")
	}

	fun changeController(starship: ActiveControlledStarship, newController: Controller) {
		map.remove(starship.controller)

		map[newController] = starship
	}

	private fun removeFromCurrentlyRidingShip(player: Player) {
		ActiveStarships.findByPassenger(player)?.removePassenger(player.uniqueId)
	}

	private fun setupPassengers(starship: ActiveControlledStarship) {
		starship.playerPilot?.let { starship.addPassenger(it.uniqueId) }

		for (otherPlayer in starship.world.players) {
			if (!starship.isWithinHitbox(otherPlayer)) {
				continue
			}
			if (ActiveStarships.findByPassenger(otherPlayer) != null) {
				continue
			}
			starship.addPassenger(otherPlayer.uniqueId)
		}
	}

	private fun setupShieldDisplayIndicators(starship: ActiveControlledStarship) {
		starship.shields
			.distinctBy(ShieldSubsystem::name)
			.associateByTo(starship.shieldBars, ShieldSubsystem::name) { shield: ShieldSubsystem ->
				// create the actualStyle boss bar
				val bar: BossBar = Bukkit.createBossBar(shield.name, BarColor.GREEN, BarStyle.SEGMENTED_10)
				if (shield.isReinforcementActive()) bar.color = BarColor.PURPLE
				// add all passengers
				starship.onlinePassengers.forEach(bar::addPlayer)
				starship.shieldBars[shield.name] = bar
				bar
			}
	}

	private fun saveLoadshipData(starship: ActiveControlledStarship, player: Player) {
		val schematic = StarshipSchematic.createSchematic(starship)

		val key = "starships.lastpiloted.${player.uniqueId}.${starship.world.name.lowercase(Locale.getDefault())}"

		Tasks.async {
			redis {
				set(key, Blueprint.createData(schematic))
			}
		}
	}

	fun isPiloted(starship: ActiveControlledStarship): Boolean {
		if (starship.controller is UnpilotedController) return false
		if (starship.controller is NoOpController) return false
		return true
	}

	fun isPiloting(player: Player): Boolean = map.any { (controller, _) -> (controller is ActivePlayerController) && controller.player == player }

	fun canTakeControl(starship: ActiveControlledStarship, player: Player): Boolean {
		return (starship.controller as? PlayerController)?.player?.uniqueId == player.uniqueId
	}

	fun unpilot(starship: ActiveControlledStarship, cancellable: Boolean = false): Boolean {
		Tasks.checkMainThread()
		val controller = starship.controller

		if (starship.isDirectControlEnabled) {
			starship.setDirectControlEnabled(false)
		} else if (starship.isDirectCruiseControlEnable) {
			starship.setDirectCruiseControlEnabled(false)
		}

		val unpilotedController = when (controller) {
			is PlayerController -> UnpilotedController(controller)
			else -> NoOpController(starship, starship.controller.damager)
		}

		if (!StarshipUnpilotEvent(starship, controller, unpilotedController, cancellable).callEvent()) return false

		map.remove(starship.controller)

		starship.setController(unpilotedController, updateMap = false)
		starship.lastUnpilotTime = System.nanoTime()

		starship.clearPassengers()

		starship.shieldBars.values.forEach { it.removeAll() }
		starship.shieldBars.clear()

		return true
	}

	operator fun get(player: Player): ActiveControlledStarship? = get(player.uniqueId)

	operator fun get(player: UUID): ActiveControlledStarship? = map.entries.firstOrNull { (controller, _) ->
		(controller as? PlayerController)?.player?.uniqueId == player
	}?.value

	operator fun get(controller: Controller) = map[controller]

	fun activateWithoutPilot(
		feedbackDestination: Audience,
		data: StarshipData,
		createController: (ActiveControlledStarship) -> Controller,
		callback: (ActiveControlledStarship) -> Unit = {}
	): Boolean {
		val world: World = data.bukkitWorld()

		val state: StarshipState = DeactivatedPlayerStarships.getSavedState(data) ?: throw SpawningException("Not detected.", world, Vec3i(data.blockKey))

		for ((key: Long, blockData: BlockData) in state.blockMap) {
			val x: Int = blockKeyX(key)
			val y: Int = blockKeyY(key)
			val z: Int = blockKeyZ(key)
			val foundData: BlockData = world.getBlockAt(x, y, z).blockData

			if (blockData.material != foundData.material) {
				val expected: String = blockData.material.name
				val found: String = foundData.material.name

				throw SpawningException(
					"Block at $x, $y, $z does not match! Expected $expected but found $found",
					world,
					Vec3i(data.blockKey)
				)
			}

			if (foundData.material == StarshipComputers.COMPUTER_TYPE) {
				if (ActiveStarships.getByComputerLocation(world, x, y, z) != null) {
					throw SpawningException(
						"Block at $x, $y, $z is the computer of a piloted ship!",
						world,
						Vec3i(data.blockKey)
					)
				}
			}
		}

		DeactivatedPlayerStarships.activateAsync(feedbackDestination, data, state, listOf()) { activePlayerStarship ->
			pilot(activePlayerStarship, createController(activePlayerStarship))

			activePlayerStarship.sendMessage(
				Component.text("Activated and piloted ").color(NamedTextColor.GREEN)
					.append(getDisplayName(data))
					.append(Component.text(" with ${activePlayerStarship.initialBlockCount} blocks."))
			)

			callback(activePlayerStarship)
		}

		return true
	}

	fun tryPilot(player: Player, data: StarshipData, callback: (ActiveControlledStarship) -> Unit = {}): Boolean {
		if (data !is PlayerStarshipData) {
			player.userErrorTitle("You cannot pilot a non-player starship!")

			return false
		}

		if (!data.isPilot(player)) {
			val captain = SLPlayer.getName(data.captain) ?: "null, <red>something's gone wrong, please contact staff"

			player.userErrorActionMessage("You're not a pilot of this, the captain is $captain")

			return false
		}

		if (!data.starshipType.actualType.canUse(player)) {
			player.userErrorActionMessage("You are not high enough level to pilot this!")
			return false
		}

		val pilotedStarship = PilotedStarships[player]
		if (pilotedStarship != null) {
			if (pilotedStarship.dataId == data._id) {
				tryRelease(pilotedStarship)
				return false
			}

			player.userErrorActionMessage("You're already piloting a starship!")
			return false
		}

		if (!StarshipPilotEvent(player, data).callEvent()) {
			return false
		}

		// handle starship being already activated
		val activeStarship = ActiveStarships[data._id]

		if (activeStarship != null) {
			if (!canTakeControl(activeStarship, player)) {
				player.userErrorActionMessage("That starship is already being piloted!")
				return false
			}

			if (!activeStarship.isWithinHitbox(player)) {
				player.userErrorAction("You need to be inside the ship to pilot it")
				return false
			}

			pilot(activeStarship, player)
			player.successActionMessage("Piloted already activated starship")
			return false
		}

		val world: World = data.bukkitWorld()

		val state: StarshipState? = DeactivatedPlayerStarships.getSavedState(data)

		if (state == null) {
			player.userErrorActionMessage("Starship has not been detected")
			return false
		}

		val carriedShips = mutableListOf<StarshipData>()

		for ((key: Long, blockData: BlockData) in state.blockMap) {
			val x: Int = blockKeyX(key)
			val y: Int = blockKeyY(key)
			val z: Int = blockKeyZ(key)
			val foundData: BlockData = world.getBlockAt(x, y, z).blockData

			if (blockData.material != foundData.material) {
				val expected: String = blockData.material.name
				val found: String = foundData.material.name
				player.userError(
					"Block at $x, $y, $z does not match! Expected $expected but found $found"
				)
				return false
			}

			if (foundData.material == StarshipComputers.COMPUTER_TYPE) {
				if (ActiveStarships.getByComputerLocation(world, x, y, z) != null) {
					player.userError(
						"Block at $x, $y, $z is the computer of a piloted ship!"
					)
					return false
				}

				DeactivatedPlayerStarships[world, x, y, z]?.takeIf { it._id != data._id }?.also { carried ->
					if (carried is PlayerStarshipData) { //TODO access system for non-player ships
						if (!carried.isPilot(player)) {
							player.userError(
								"Block at $x $y $z is a ship computer which you are not a pilot of!"
							)
							return false
						}

						carriedShips.add(carried)
					} else {
						player.userError("Block at $x, $y, $z is a non-player ship computer!")

						return false
					}
				}
			}
		}

		DeactivatedPlayerStarships.activateAsync(player, data, state, carriedShips) { activePlayerStarship ->
			// if the player logs out while it is piloting, deactivate it
			if (!player.isOnline) {
				DeactivatedPlayerStarships.deactivateAsync(activePlayerStarship)
				return@activateAsync
			}

			if (!activePlayerStarship.isWithinHitbox(player)) {
				player.userErrorAction("You need to be inside the ship to pilot it.")
				DeactivatedPlayerStarships.deactivateAsync(activePlayerStarship)
				return@activateAsync
			}

			if (activePlayerStarship.drillCount > 16) {
				player.userErrorAction("Ships cannot have more than 16 drills! Count: ${activePlayerStarship.drillCount}")
				DeactivatedPlayerStarships.deactivateAsync(activePlayerStarship)
				return@activateAsync
			}

			if (!activePlayerStarship.type.canPilotIn(world.ion)) {
				player.userError("${activePlayerStarship.type} can't be piloted in this world!")
				DeactivatedPlayerStarships.deactivateAsync(activePlayerStarship)
				return@activateAsync
			}

			// Check required subsystems
			// TODO: band-aid to override multiblock requirements in creative
			if (!activePlayerStarship.world.ion.hasFlag(WorldFlag.NO_SUPERCAPITAL_REQUIREMENTS)) {
				for (requiredSubsystem in activePlayerStarship.balancing.requiredMultiblocks) {
					if (!requiredSubsystem.checkRequirements(activePlayerStarship.subsystems)) {
						player.userError("Subsystem requirement not met! ${requiredSubsystem.failMessage}")
						DeactivatedPlayerStarships.deactivateAsync(activePlayerStarship)
						return@activateAsync
					}
				}

				// A detected reactor sign does not guarantee its full shape was detected as part of this ship.
				for (reactor in activePlayerStarship.subsystems.filterIsInstance<SupercapitalReactorSubsystem<*>>()) {
					val (x, y, z) = reactor.pos
					val sign = getBlockIfLoaded(activePlayerStarship.world, x, y, z)?.getState(false) as? Sign

					if (sign == null || !reactor.multiblock.isDetectedWithShip(sign, activePlayerStarship)) {
						player.userError("A reactor is not fully contained in the detected ship.")
						DeactivatedPlayerStarships.deactivateAsync(activePlayerStarship)
						return@activateAsync
					}
				}

				// Check forbidden subsystems
				for (forbiddenSubsystem in activePlayerStarship.balancing.forbiddenMultiblocks) {
					if (!forbiddenSubsystem.checkRequirements(activePlayerStarship.subsystems)) {
						player.userError("Forbidden subsystem detected! ${forbiddenSubsystem.failMessage}")
						DeactivatedPlayerStarships.deactivateAsync(activePlayerStarship)
						return@activateAsync
					}
				}
			}

			for (subsystem in activePlayerStarship.weapons) {
				if (subsystem !is BalancedWeaponSubsystem<*>) continue
				for (incompatibleSubsystem in subsystem.balancing.fireRestrictions.incompatibleMultiblocks) {
					if (!incompatibleSubsystem.checkRequirements(activePlayerStarship.subsystems)) {
						player.userError("Subsystem requirement not met! ${incompatibleSubsystem.failMessage}")
						DeactivatedPlayerStarships.deactivateAsync(activePlayerStarship)
						return@activateAsync
					}
				}
			}

			for (subsystem in activePlayerStarship.commandBursts) {
				for (incompatibleSubsystem in subsystem.balancing.activateRestrictions.incompatibleMultiblocks) {
					if (!incompatibleSubsystem.checkRequirements(activePlayerStarship.subsystems)) {
						player.userError("Subsystem requirement not met! ${incompatibleSubsystem.failMessage}")
						DeactivatedPlayerStarships.deactivateAsync(activePlayerStarship)
						return@activateAsync
					}
				}
			}

			// Limit mining laser tiers and counts
			val miningLasers = activePlayerStarship.subsystems.filterIsInstance<MiningLaserSubsystem>()
			if (activePlayerStarship.type != StarshipType.PLATFORM && miningLasers.any { it.multiblock.tier != activePlayerStarship.type.miningLaserTier }) {
				player.userErrorAction("Your starship can only support tier ${activePlayerStarship.type.miningLaserTier} mining lasers!")
				DeactivatedPlayerStarships.deactivateAsync(activePlayerStarship)
				return@activateAsync
			}

			val landingGear = activePlayerStarship.subsystems.filterIsInstance<LandingGearSubsystem>()
			for (landingGearSubsystem in landingGear) {
				landingGearSubsystem.setExtended(false)
			}

			pilot(activePlayerStarship, player)

			player.sendMessage(
				Component.text("Activated and piloted ").color(NamedTextColor.GREEN)
					.append(activePlayerStarship.getDisplayName())
					.append(Component.text(" with ${activePlayerStarship.initialBlockCount} blocks."))
			)
			log.info("${player.displayName().plainText()} piloted ${activePlayerStarship.getDisplayName().plainText()}" +
					" with ${activePlayerStarship.initialBlockCount} blocks, at ${player.world.name}, ${player.location.blockX}, ${player.location.blockY}, ${player.location.blockZ}")

			if (activePlayerStarship.isOversized()) {
				player.userError("Ship is over max block count! Power output reduced by ${(ReactorSubsystem.OVERSIZE_POWER_PENALTY * 100).toInt()}%!")
			}

			if (carriedShips.any()) {
				player.information(
					"${carriedShips.size} carried ship${if (carriedShips.size != 1) "s" else ""}."
				)
			}

			val pilotSound = data.starshipType.actualType.balancing.shipSounds.pilot.sound
			if (activePlayerStarship.rewardsProviders.filterIsInstance<StandardRewardsProvider>().isEmpty()) {
				activePlayerStarship.rewardsProviders.add(StandardRewardsProvider(activePlayerStarship))
			}

			playSoundInRadius(player.location, 10_000.0, pilotSound)

			callback(activePlayerStarship)
		}

		return true
	}

	fun tryRelease(starship: ActiveControlledStarship, bypassCombatTag: Boolean = false, onDeactivated: () -> Unit = {}): Boolean {
		val controller = starship.controller

		if (!StarshipReleaseEvent(starship, controller).callEvent()) return false
		log.info("${starship.controller.name} unpiloted ${starship.getDisplayNamePlain()} (${starship.initialBlockCount}) at ${starship.world.name}, ${starship.centerOfMass}")

		if (Hyperspace.isMoving(starship)) {
			starship.alertSubtitle("Cannot release while in hyperspace!")
			return false
		}

		// Keep pilot for info even after unpilot
		val oldController = starship.controller

		if (oldController is PlayerController) {
			val player = oldController.player
			val touching = player.getSettingOrThrow(PlayerSettings::releaseTouchVerification) &&
				starship.isTouchingExternalBlock()

			// A touching ship in a protected safezone may not release or unpilot, including while combat tagged.
			if (touching && ProtectionListener.isProtectedCity(player.location)) {
				releaseVerifications.remove(player.uniqueId)
				player.userError("You can't release here your ship is touching something nearby")
				return false
			}

			//The pre existing combat unpiloting
			if (!bypassCombatTag && isCombatTagged(player)) {
				releaseVerifications.remove(player.uniqueId)
				unpilot(starship)
				oldController.alert("Your starship is in combat! It will be unpiloted instead!")

				return false
			}

			if (touching && !hasConfirmedRelease(player, starship)) {
				player.userError(
					"The ship is touching something nearby so redetection here may not work. Attempt to release again within 5 seconds to confirm your release"
				)
				return false
			}

			releaseVerifications.remove(player.uniqueId)
		}

		unpilot(starship)

		DeactivatedPlayerStarships.deactivateAsync(starship, callback = onDeactivated)

		playSoundInRadius(
			starship.centerOfMass.toLocation(starship.world),
			10_000.0,
			starship.balancing.shipSounds.release.sound
		)

		controller.successActionMessage("Released ${starship.getDisplayNameMiniMessage()}")
		return true
	}

	private fun isCombatTagged(player: Player): Boolean {
		return CombatTimer.isNpcCombatTagged(player) || CombatTimer.isPvpCombatTagged(player)
	}

	private fun hasConfirmedRelease(player: Player, starship: ActiveControlledStarship): Boolean {
		val now = System.currentTimeMillis()
		val pending = releaseVerifications[player.uniqueId]

		if (pending?.starship === starship && now <= pending.expiresAt) {
			releaseVerifications.remove(player.uniqueId)
			return true
		}

		releaseVerifications[player.uniqueId] = PendingReleaseVerification(
			starship = starship,
			expiresAt = now + RELEASE_VERIFICATION_TIMEOUT_MILLIS
		)
		return false
	}

	internal fun ActiveControlledStarship.isTouchingExternalBlock(): Boolean {
		for (key in blocks) {
			val x = blockKeyX(key)
			val y = blockKeyY(key)
			val z = blockKeyZ(key)

			for (offsetX in -1..1) {
				for (offsetY in -1..1) {
					for (offsetZ in -1..1) {
						if (offsetX == 0 && offsetY == 0 && offsetZ == 0) continue

						val nearbyX = x + offsetX
						val nearbyY = y + offsetY
						val nearbyZ = z + offsetZ

						if (nearbyY < world.minHeight || nearbyY >= world.maxHeight) continue
						if (contains(nearbyX, nearbyY, nearbyZ)) continue

						if (!world.getBlockAt(nearbyX, nearbyY, nearbyZ).type.isAir) {
							return true
						}
					}
				}
			}
		}

		return false
	}

	/**
	 * Checks the damager list for recent non-allied player damagers.
	 *
	 * Returns true if any are found
	 **/
	fun checkDamagers(starship: ActiveControlledStarship): Boolean {
		val playerPilot = (starship.controller as? PlayerController)?.player ?: return false
		val pilotNation = PlayerCache[playerPilot].nationOid ?: return false

		return starship.damagers
			.any { (damager, data) ->
				if (damager !is PlayerDamager) return@any false
				if (data.lastDamaged < ShipKillXP.damagerExpiration) return@any false

				val otherPlayer = damager.player

				val otherData = PlayerCache[otherPlayer]
				val otherNation = otherData.nationOid ?: return@any false

				return@any RelationCache[pilotNation, otherNation] < NationRelation.Level.FRIENDLY
			}
	}

	/**
	 * Checks for enemied players within 500 blocks
	 **/
	fun checkSurroundingPlayers(starship: ActiveControlledStarship): Boolean {
		val playerPilot = (starship.controller as? PlayerController)?.player ?: return false
		val pilotNation = PlayerCache[playerPilot].nationOid ?: return false

		val allPlayers = starship.world.getNearbyPlayers(starship.centerOfMass.toLocation(starship.world), 500.0)

		return allPlayers.any { otherPlayer ->
			if (!isPiloting(otherPlayer)) return@any false

			val otherData = PlayerCache[otherPlayer]
			val otherNation = otherData.nationOid ?: return@any false

			return@any RelationCache[pilotNation, otherNation] <= NationRelation.Level.UNFRIENDLY
		}
	}

	fun getDisplayName(data: StarshipData): Component = data.name?.let { MiniMessage.miniMessage().deserialize(it) } ?: data.starshipType.actualType.displayNameComponent

}
