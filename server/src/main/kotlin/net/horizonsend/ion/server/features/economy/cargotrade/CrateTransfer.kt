package net.horizonsend.ion.server.features.economy.cargotrade

import net.horizonsend.ion.server.features.cache.trade.CargoCrates
import net.horizonsend.ion.server.gui.invui.misc.util.input.validator.ValidatorResult
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/**
 * Result of consuming a single crate during an import.
 *
 * [CONSUMED] removes the crate, [SKIP] leaves it in place, [STOP] aborts the whole loop.
 */
enum class ConsumeResult { CONSUMED, SKIP, STOP }

/**
 * Pluggable crate delivery for purchases.
 *
 * The default implementation drops crates at the player's feet ([PlayerDropCrateSink]).
 */
interface CrateSink {
	/**
	 * Called synchronously before payment. A failure aborts the purchase with its message.
	 */
	fun validate(player: Player): ValidatorResult<*> = ValidatorResult.ValidatorSuccessEmpty

	/**
	 * Called synchronously after payment.
	 * Must eventually call [dropRemainder] exactly once with the number of undelivered crates (may be 0).
	 */
	fun deliver(player: Player, crateItem: ItemStack, count: Int, dropRemainder: (Int) -> Unit)

	/**
	 * How many crates this sink can accept for [player], or null to use the default
	 * shipment-size limit. Called synchronously when sizing the purchase amount prompt.
	 */
	fun maxCrateCount(player: Player): Int? = null
}

/**
 * Drops every crate at the player's feet. Reproduces the original behaviour.
 */
object PlayerDropCrateSink : CrateSink {
	override fun deliver(player: Player, crateItem: ItemStack, count: Int, dropRemainder: (Int) -> Unit) {
		dropRemainder(count)
	}
}

/**
 * Pluggable crate source for imports.
 *
 * The default implementation reads the player's inventory ([PlayerInventoryCrateSource]).
 */
interface CrateSource {
	/** Message shown when no eligible crates were found. */
	val emptyMessage: String

	/** Synchronously collect the shipment IDs of all eligible crates. */
	fun collectShipmentIds(): Set<String>

	/**
	 * Synchronously iterate over every eligible crate, feeding its shipment ID to [consumer].
	 * Crates for which [consumer] returns [ConsumeResult.CONSUMED] are removed.
	 * Iteration stops early if [consumer] returns [ConsumeResult.STOP].
	 */
	fun consumeCrates(consumer: (shipmentId: String) -> ConsumeResult)

	/** Called on every exit path of an import, including empty, offline and failed ones. */
	fun onImportFinished() {}
}

/**
 * Reads and clears cargo crates from the player's inventory. Reproduces the original behaviour.
 */
class PlayerInventoryCrateSource(private val player: Player) : CrateSource {
	override val emptyMessage: String = "No cargo crates with a mission in your inventory to import!"

	override fun collectShipmentIds(): Set<String> = player.inventory.asSequence()
		.filterNotNull()
		.filter { CargoCrates[it] != null }
		.mapNotNull { ShipmentManager.getShipmentItemId(it) }
		.toSet()

	override fun consumeCrates(consumer: (shipmentId: String) -> ConsumeResult) {
		for ((index: Int, item: ItemStack?) in player.inventory.contents.withIndex()) {
			if (item == null) {
				continue
			}

			val shipmentId = ShipmentManager.getShipmentItemId(item) ?: continue

			when (consumer(shipmentId)) {
				ConsumeResult.CONSUMED -> player.inventory.setItem(index, null)
				ConsumeResult.STOP -> return
				ConsumeResult.SKIP -> {}
			}
		}
	}
}
