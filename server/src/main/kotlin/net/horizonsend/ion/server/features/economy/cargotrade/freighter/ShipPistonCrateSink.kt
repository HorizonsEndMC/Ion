package net.horizonsend.ion.server.features.economy.cargotrade.freighter

import net.horizonsend.ion.common.extensions.success
import net.horizonsend.ion.common.extensions.userError
import net.horizonsend.ion.server.features.economy.cargotrade.CrateSink
import net.horizonsend.ion.server.features.starship.DeactivatedPlayerStarships
import net.horizonsend.ion.server.features.starship.active.ActiveControlledStarship
import net.horizonsend.ion.server.gui.invui.misc.util.input.validator.ValidatorResult
import org.bukkit.block.Block
import org.bukkit.block.ShulkerBox
import org.bukkit.block.data.Directional
import org.bukkit.entity.Player
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.BlockStateMeta
import kotlin.math.min

/**
 * A [CrateSink] that places purchased crates on the free sticky pistons of a Jump Freighter.
 * Any crates that cannot be placed are dropped at the player's feet.
 */
class ShipPistonCrateSink(private val starship: ActiveControlledStarship) : CrateSink {
	override fun validate(player: Player): ValidatorResult<*> = FreighterCargoTransfer.validateShip(player, starship)

	/**
	 * How many crates the ship can actually take right now: free piston slots, capped by the
	 * remaining crate limit. Matches what [deliver] can place, so the prompt never offers more.
	 */
	override fun maxCrateCount(player: Player): Int {
		val keys = starship.blocks
		val slots = FreighterCargoTransfer.findPistonSlots(starship.world, keys).size
		val existing = FreighterCargoTransfer.countExistingCrates(starship.world, keys)
		val capacity = FreighterCargoTransfer.remainingCrateCapacity(starship.type, starship.blocks.size, existing)

		return min(slots, capacity)
	}

	override fun deliver(player: Player, crateItem: ItemStack, count: Int, dropRemainder: (Int) -> Unit) {
		FreighterCargoTransfer.runReleaseCycle(
			player, starship,
			onReleased = { data ->
				val world = starship.world
				val state = DeactivatedPlayerStarships.getSavedState(data)
				var placed = 0

				if (state == null) {
					player.userError("Could not read your starship after release, dropping the crates at your feet!")
				} else {
					val slots = FreighterCargoTransfer.findPistonSlots(world, state.blockMap.keys)
					val existing = FreighterCargoTransfer.countExistingCrates(world, state.blockMap.keys)
					val capacity = FreighterCargoTransfer.remainingCrateCapacity(starship.type, state.blockMap.size, existing)
					val cap = min(slots.size, capacity)

					for (slot in slots.take(cap)) {
						try {
							if (placeCrate(player, crateItem, slot)) placed++
						} catch (e: Exception) {
							e.printStackTrace()
						}
					}
				}

				val dropped = count - placed
				dropRemainder(dropped)
				player.success("Placed $placed of $count cargo crates on your starship${if (dropped > 0) ", dropped $dropped at your feet!" else "!"}")
				FreighterCargoTransfer.redetectAndRepilot(player, data)
			},
			onFailed = {
				player.userError("Failed to release your starship, dropping the crates at your feet!")
				dropRemainder(count)
			}
		)
	}

	/**
	 * Places one crate on [slot] via a simulated [BlockPlaceEvent], so CrateRestrictions and the
	 * protection listener apply exactly as for a manual placement. Returns false if it was denied.
	 */
	private fun placeCrate(player: Player, crateItem: ItemStack, slot: PistonSlot): Boolean {
		val target: Block = slot.target
		val replacedState = target.state

		val data = crateItem.type.createBlockData() as Directional
		data.facing = slot.face

		val event = BlockPlaceEvent(target, replacedState, slot.piston, crateItem, player, true, EquipmentSlot.HAND)
		if (!event.callEvent() || !event.canBuild()) return false

		target.setBlockData(data, true)

		val itemMeta = crateItem.itemMeta
		val placedBox = target.state as ShulkerBox
		placedBox.customName(itemMeta.displayName())

		val itemState = (itemMeta as? BlockStateMeta)?.blockState as? ShulkerBox
		if (itemState != null) {
			placedBox.snapshotInventory.contents = itemState.inventory.contents.map { it?.clone() }.toTypedArray()
			itemState.persistentDataContainer.copyTo(placedBox.persistentDataContainer, true)
		} else {
			itemMeta.persistentDataContainer.copyTo(placedBox.persistentDataContainer, true)
		}

		placedBox.update(true, false)
		return true
	}
}
