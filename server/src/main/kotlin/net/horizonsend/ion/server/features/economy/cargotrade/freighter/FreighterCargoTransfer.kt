package net.horizonsend.ion.server.features.economy.cargotrade.freighter

import net.horizonsend.ion.common.database.schema.starships.PlayerStarshipData
import net.horizonsend.ion.common.extensions.hint
import net.horizonsend.ion.common.extensions.serverErrorActionMessage
import net.horizonsend.ion.common.extensions.userError
import net.horizonsend.ion.server.configuration.ConfigurationFiles
import net.horizonsend.ion.server.features.economy.cargotrade.ShipmentManager
import net.horizonsend.ion.server.features.economy.city.TradeCities
import net.horizonsend.ion.server.features.economy.city.TradeCityData
import net.horizonsend.ion.server.features.nations.region.Regions
import net.horizonsend.ion.server.features.nations.region.types.RegionTerritory
import net.horizonsend.ion.server.features.player.CombatTimer
import net.horizonsend.ion.server.features.starship.DeactivatedPlayerStarships
import net.horizonsend.ion.server.features.starship.PilotedStarships
import net.horizonsend.ion.server.features.starship.StarshipDetection
import net.horizonsend.ion.server.features.starship.StarshipType
import net.horizonsend.ion.server.features.starship.active.ActiveControlledStarship
import net.horizonsend.ion.server.features.starship.control.movement.StarshipCruising
import net.horizonsend.ion.server.features.starship.hyperspace.Hyperspace
import net.horizonsend.ion.server.gui.invui.misc.util.input.validator.ValidatorResult
import net.horizonsend.ion.server.miscellaneous.utils.Tasks
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.blockKeyX
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.blockKeyY
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.blockKeyZ
import net.horizonsend.ion.server.miscellaneous.utils.isShulkerBox
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.data.type.Piston
import org.bukkit.entity.Player
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min
import kotlin.math.sqrt

/**
 * A sticky piston slot on a ship that can hold a cargo crate.
 *
 * [target] is the air block the crate is placed in, [piston] is the sticky piston it is placed against,
 * and [face] is the direction the crate faces (the piston's facing).
 */
data class PistonSlot(val target: Block, val piston: Block, val face: BlockFace)

/**
 * Orchestrates the Jump Freighter cargo flows: validation, piston slot scanning,
 * the release -> mutate -> re-detect -> re-pilot cycle, and import.
 */
object FreighterCargoTransfer {
	/** Ships that currently have a cargo operation running, to prevent double clicks. */
	private val busyShips = ConcurrentHashMap.newKeySet<String>()

	fun isBusy(starship: ActiveControlledStarship): Boolean = starship.dataId.toString() in busyShips

	/**
	 * Checks that the economy flag is on and the player is standing in an active trade city.
	 */
	fun checkInTradeCity(player: Player): ValidatorResult<TradeCityData> {
		if (!ConfigurationFiles.featureFlags().economy) {
			return ValidatorResult.FailureResult(text("Economy features are currently disabled!", NamedTextColor.RED))
		}

		val territory = Regions.findFirstOf<RegionTerritory>(player.location)
			?: return ValidatorResult.FailureResult(text("You must be inside a trade city to use the Freighter Cargo Unit!",
				NamedTextColor.RED))

		val city = TradeCities.getIfCity(territory)
			?: return ValidatorResult.FailureResult(text("You must be inside an active trade city to use the Freighter Cargo Unit!",
				NamedTextColor.RED))

		return ValidatorResult.ValidatorSuccessSingleEntry(city)
	}

	/**
	 * Shared pre-checks for Export and Import. Each failure explains itself.
	 */
	fun validateShip(player: Player, starship: ActiveControlledStarship): ValidatorResult<Any> {
		if (starship.playerPilot != player) {
			return ValidatorResult.FailureResult(text("You are not the pilot of this starship!", NamedTextColor.RED))
		}

		if (starship.type != StarshipType.JUMP_FREIGHTER) {
			return ValidatorResult.FailureResult(text("Only Jump Freighters can use the Freighter Cargo Unit!", NamedTextColor.RED))
		}

		if (StarshipCruising.isCruising(starship) || starship.isDirectControlEnabled || starship.isMoving) {
			return ValidatorResult.FailureResult(text("Your starship must be stationary!", NamedTextColor.RED))
		}

		if (Hyperspace.isMoving(starship)) {
			return ValidatorResult.FailureResult(text("Your starship cannot be in hyperspace!", NamedTextColor.RED))
		}

		if (CombatTimer.isNpcCombatTagged(player) || CombatTimer.isPvpCombatTagged(player)) {
			return ValidatorResult.FailureResult(text("You are combat tagged!", NamedTextColor.RED))
		}

		if (starship.isTouchingExternalBlock()) {
			return ValidatorResult.FailureResult(text("Your starship is touching external blocks!", NamedTextColor.RED))
		}

		if (isBusy(starship)) {
			return ValidatorResult.FailureResult(text("Another cargo operation is already running on this starship!", NamedTextColor.RED))
		}

		return ValidatorResult.ValidatorSuccessEmpty
	}

	/**
	 * Finds every usable sticky piston slot on the ship, matching CrateRestrictions' placement rules:
	 * a retracted sticky piston, an air target, one air block beyond it, and no adjacent shulker.
	 * Scanning stops as soon as [limit] slots are found, so callers that only need a bounded number
	 * of slots never pay for a full sweep of a 32k block ship.
	 */
	fun findPistonSlots(world: World, keys: Iterable<Long>, limit: Int = Int.MAX_VALUE): List<PistonSlot> {
		val slots = mutableListOf<PistonSlot>()

		if (limit <= 0) return slots

		for (key in keys) {
			val x = blockKeyX(key)
			val y = blockKeyY(key)
			val z = blockKeyZ(key)

			val pistonBlock = world.getBlockAt(x, y, z)
			if (pistonBlock.type != Material.STICKY_PISTON) continue

			val pistonData = pistonBlock.blockData as? Piston ?: continue
			if (pistonData.isExtended) continue

			val face = pistonData.facing
			val target = pistonBlock.getRelative(face)
			if (target.type != Material.AIR) continue
			if (target.getRelative(face).type != Material.AIR) continue

			if (hasAdjacentCrate(world, target)) continue

			slots += PistonSlot(target, pistonBlock, face)
			if (slots.size >= limit) return slots
		}

		return slots
	}

	private fun hasAdjacentCrate(world: World, center: Block): Boolean {
		for (x in -1..1) {
			for (y in -1..1) {
				for (z in -1..1) {
					if (x == 0 && y == 0 && z == 0) continue
					if (world.getBlockAt(center.x + x, center.y + y, center.z + z).type.isShulkerBox) return true
				}
			}
		}

		return false
	}

	/**
	 * Remaining crate capacity for a ship of [size] blocks that already has [existingCrates] crates,
	 * using the same formula as StarshipDetection.
	 */
	fun remainingCrateCapacity(type: StarshipType, size: Int, existingCrates: Int): Int {
		val maxCrates = (min(0.015 * size, sqrt(size.toDouble())) * type.crateLimitMultiplier).toInt()
		return (maxCrates - existingCrates).coerceAtLeast(0)
	}

	/** Counts the cargo crate (shulker box) blocks on the ship. */
	fun countExistingCrates(world: World, keys: Iterable<Long>): Int {
		var count = 0

		for (key in keys) {
			if (world.getBlockAt(blockKeyX(key), blockKeyY(key), blockKeyZ(key)).type.isShulkerBox) count++
		}

		return count
	}

	/**
	 * Releases the ship, then runs [onReleased] on the main thread once it is deactivated.
	 * If the release cannot start, [onFailed] runs instead and the ship stays piloted.
	 */
	fun runReleaseCycle(
		player: Player,
		starship: ActiveControlledStarship,
		onReleased: (PlayerStarshipData) -> Unit,
		onFailed: () -> Unit
	) {
		val data = starship.data

		if (data !is PlayerStarshipData) {
			player.userError("This starship cannot be released for a cargo transfer!")
			onFailed()
			return
		}

		val id = data._id.toString()

		if (!busyShips.add(id)) {
			player.userError("Another cargo operation is already running on this starship!")
			onFailed()
			return
		}

		val released = PilotedStarships.tryRelease(starship, onDeactivated = { onReleased(data) })

		if (!released) {
			busyShips.remove(id)
			onFailed()
		}
	}

	/**
	 * Re-detects the ship async and re-pilots the player on the main thread.
	 * The busy flag is always cleared. If detection fails, the ship stays released.
	 */
	fun redetectAndRepilot(player: Player, data: PlayerStarshipData) {
		val id = data._id.toString()

		Tasks.async {
			val state = try {
				StarshipDetection.detectNewState(data, player)
			} catch (e: StarshipDetection.DetectionFailedException) {
				player.serverErrorActionMessage("${e.message} Re-detection failed, your starship stays released!")
				player.hint("Is it touching another structure?")
				busyShips.remove(id)
				return@async
			} catch (e: Exception) {
				e.printStackTrace()
				player.serverErrorActionMessage("Unexpected error while re-detecting your starship, it stays released!")
				busyShips.remove(id)
				return@async
			}

			DeactivatedPlayerStarships.updateState(data, state)

			Tasks.sync {
				busyShips.remove(id)

				if (player.isOnline) {
					PilotedStarships.tryPilot(player, data)
				}
			}
		}
	}

	/**
	 * Import flow: validates, pre-scans for crates, releases the ship, then turns in every
	 * eligible crate on it via ShipmentManager.onImport.
	 */
	fun startImport(player: Player, starship: ActiveControlledStarship, city: TradeCityData) {
		val validation = validateShip(player, starship)
		if (!validation.isSuccess()) {
			validation.sendReasonIfFailure(player)
			return
		}

		if (countExistingCrates(starship.world, starship.blocks) <= 0) {
			player.userError("Your starship has no cargo crates to import!")
			return
		}

		runReleaseCycle(
			player, starship,
			onReleased = { data ->
				val keys = DeactivatedPlayerStarships.getSavedState(data)?.blockMap?.keys

				if (keys == null) {
					player.userError("Could not read your starship's cargo after release, re-detecting to restore control!")
					redetectAndRepilot(player, data)
				} else {
					ShipmentManager.onImport(player, city, ShipCrateSource(player, data, keys))
				}
			},
			onFailed = {
				player.userError("Failed to release your starship for cargo import!")
			}
		)
	}
}
