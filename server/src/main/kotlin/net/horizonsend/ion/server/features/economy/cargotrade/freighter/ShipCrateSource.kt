package net.horizonsend.ion.server.features.economy.cargotrade.freighter

import net.horizonsend.ion.common.database.schema.starships.PlayerStarshipData
import net.horizonsend.ion.server.features.cache.trade.CargoCrates
import net.horizonsend.ion.server.features.economy.cargotrade.ConsumeResult
import net.horizonsend.ion.server.features.economy.cargotrade.CrateSource
import net.horizonsend.ion.server.features.economy.cargotrade.ShipmentManager
import net.horizonsend.ion.server.listener.misc.ProtectionListener
import net.horizonsend.ion.server.miscellaneous.registrations.persistence.NamespacedKeys
import net.horizonsend.ion.server.miscellaneous.utils.bukkitWorld
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.blockKeyX
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.blockKeyY
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.blockKeyZ
import net.horizonsend.ion.server.miscellaneous.utils.isShulkerBox
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.ShulkerBox
import org.bukkit.entity.Player
import org.bukkit.persistence.PersistentDataType

/**
 * A [CrateSource] that reads and removes cargo crates from a (released) Jump Freighter,
 * instead of from the player's inventory.
 */
class ShipCrateSource(
	private val player: Player,
	private val data: PlayerStarshipData,
	private val keys: Collection<Long>
) : CrateSource {
	override val emptyMessage: String = "No cargo crates with a mission on your starship to import!"

	private val world: World = data.bukkitWorld()

	/** Scans the ship's blocks for eligible cargo crates, returning their block keys and shipment IDs. */
	private fun eligibleCrates(): List<Pair<Long, String>> {
		val crates = mutableListOf<Pair<Long, String>>()

		for (key in keys) {
			val block = world.getBlockAt(blockKeyX(key), blockKeyY(key), blockKeyZ(key))
			if (!block.type.isShulkerBox) continue

			val box = block.state as? ShulkerBox ?: continue
			if (CargoCrates[box] == null) continue
			if (ProtectionListener.denyBlockAccess(player, block.location, null)) continue

			val shipmentId = shipmentIdOf(box) ?: continue
			crates += key to shipmentId
		}

		return crates
	}

	private fun shipmentIdOf(box: ShulkerBox): String? {
		val paper = box.inventory.getItem(0)
		val fromPaper = paper?.let { ShipmentManager.getShipmentItemId(it) }

		return fromPaper ?: box.persistentDataContainer.get(NamespacedKeys.CARGO_CRATE, PersistentDataType.STRING)
	}

	override fun collectShipmentIds(): Set<String> = eligibleCrates().map { it.second }.toSet()

	override fun consumeCrates(consumer: (shipmentId: String) -> ConsumeResult) {
		for ((key, shipmentId) in eligibleCrates()) {
			when (consumer(shipmentId)) {
				ConsumeResult.CONSUMED -> {
					val block = world.getBlockAt(blockKeyX(key), blockKeyY(key), blockKeyZ(key))
					if (block.type.isShulkerBox) {
						block.setType(Material.AIR, false)
					}
				}

				ConsumeResult.STOP -> return
				ConsumeResult.SKIP -> {}
			}
		}
	}

	override fun onImportFinished() {
		FreighterCargoTransfer.redetectAndRepilot(player, data)
	}
}
