package net.horizonsend.ion.server.gui.invui.economy

import net.horizonsend.ion.common.utils.text.colors.HEColorScheme.Companion.HE_MEDIUM_GRAY
import net.horizonsend.ion.server.features.economy.cargotrade.ShipmentManager
import net.horizonsend.ion.server.features.economy.cargotrade.freighter.FreighterCargoTransfer
import net.horizonsend.ion.server.features.economy.cargotrade.freighter.ShipPistonCrateSink
import net.horizonsend.ion.server.features.gui.GuiItem
import net.horizonsend.ion.server.features.starship.active.ActiveControlledStarship
import net.horizonsend.ion.server.gui.invui.InvUIWindowWrapper
import net.horizonsend.ion.server.gui.invui.misc.util.input.validator.ValidatorResult
import net.horizonsend.ion.server.gui.invui.utils.buttons.FeedbackLike
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import xyz.xenondevs.invui.gui.Gui
import xyz.xenondevs.invui.window.Window
import java.util.function.Supplier

/**
 * The menu opened by the Freighter Cargo Unit sign. Export buys a shipment and places the crates
 * on the ship's pistons; Import turns in every eligible crate on the ship.
 */
class FreighterCargoMenu(
	viewer: Player,
	private val starship: ActiveControlledStarship
) : InvUIWindowWrapper(viewer) {
	override fun buildWindow(): Window {
		val gui = Gui.normal()
			.setStructure(
				". . .",
				"e . i",
				". c ."
			)
			.addIngredient('e', exportButton)
			.addIngredient('i', importButton)
			.addIngredient('c', parentOrBackButton())
			.build()

		return normalWindow(gui)
	}

	override fun buildTitle(): Component = text("Freighter Cargo Unit")

	private val exportDescription = listOf(
		text("Buys a shipment from the trade city and places the crates", HE_MEDIUM_GRAY),
		text("on the free sticky pistons of your starship.", HE_MEDIUM_GRAY)
	)

	private val importDescription = listOf(
		text("Turns in every eligible cargo crate on your starship,", HE_MEDIUM_GRAY),
		text("exactly like the importer NPC.", HE_MEDIUM_GRAY)
	)

	private val exportButton = FeedbackLike.withHandler(
		{ GuiItem.PLUS.makeItem(text("Export Cargo")) },
		fallbackLoreProvider = Supplier { exportDescription },
		clickHandler = { _, _ -> handleExport() }
	)

	private val importButton = FeedbackLike.withHandler(
		{ GuiItem.MINUS.makeItem(text("Import Cargo")) },
		fallbackLoreProvider = Supplier { importDescription },
		clickHandler = { _, _ -> handleImport() }
	)

	private fun handleExport() {
		val cityResult = FreighterCargoTransfer.checkInTradeCity(viewer)
		if (!cityResult.isSuccess()) return exportButton.updateWith(cityResult)

		val shipResult = FreighterCargoTransfer.validateShip(viewer, starship)
		if (!shipResult.isSuccess()) return exportButton.updateWith(shipResult)

		val city = cityResult.result ?: return exportButton.updateWith(cityResult)

		// Capacity first: it is a single pass, and it bounds the piston sweep to the slots we can fill.
		val existing = FreighterCargoTransfer.countExistingCrates(starship.world, starship.blocks)
		val capacity = FreighterCargoTransfer.remainingCrateCapacity(starship.type, starship.blocks.size, existing)
		if (capacity <= 0) {
			return exportButton.updateWith(ValidatorResult.FailureResult<Any>(text("Your starship has reached its cargo crate limit!",
				NamedTextColor.RED)))
		}

		if (FreighterCargoTransfer.findPistonSlots(starship.world, starship.blocks, capacity).isEmpty()) {
			return exportButton.updateWith(ValidatorResult.FailureResult<Any>(text("Your starship has no free sticky pistons for cargo crates!",
				NamedTextColor.RED)))
		}

		viewer.closeInventory()
		ShipmentManager.openShipmentSelectMenu(viewer, city, ShipPistonCrateSink(starship))
	}

	private fun handleImport() {
		val cityResult = FreighterCargoTransfer.checkInTradeCity(viewer)
		if (!cityResult.isSuccess()) return importButton.updateWith(cityResult)

		val shipResult = FreighterCargoTransfer.validateShip(viewer, starship)
		if (!shipResult.isSuccess()) return importButton.updateWith(shipResult)

		val city = cityResult.result ?: return importButton.updateWith(cityResult)

		if (FreighterCargoTransfer.countExistingCrates(starship.world, starship.blocks) <= 0) {
			return importButton.updateWith(ValidatorResult.FailureResult<Any>(text("Your starship has no cargo crates to import!", NamedTextColor.RED)))
		}

		viewer.closeInventory()
		FreighterCargoTransfer.startImport(viewer, starship, city)
	}
}
