package net.horizonsend.ion.server.features.multiblock.type.starship

import net.horizonsend.ion.common.extensions.userError
import net.horizonsend.ion.server.features.multiblock.Multiblock
import net.horizonsend.ion.server.features.multiblock.shape.MultiblockShape
import net.horizonsend.ion.server.features.multiblock.type.DisplayNameMultilblock
import net.horizonsend.ion.server.features.multiblock.type.InteractableMultiblock
import net.horizonsend.ion.server.features.starship.StarshipType
import net.horizonsend.ion.server.features.starship.active.ActiveStarships
import net.horizonsend.ion.server.gui.invui.economy.FreighterCargoMenu
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import org.bukkit.block.Sign
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerInteractEvent

object FreighterCargoMultiblock : Multiblock(), DisplayNameMultilblock, InteractableMultiblock {
	override val name: String = "freightercargo"

	override val displayName: Component get() = text("Freighter Cargo Unit")
	override val description: Component get() = text("Loads and unloads cargo crates on the pistons of a Jump Freighter.")

	override val signText = createSignText(
		line1 = "&3Freighter",
		line2 = "&3Cargo Unit",
		line3 = null,
		line4 = null
	)

	override fun onSignInteract(sign: Sign, player: Player, event: PlayerInteractEvent) {
		val starship = ActiveStarships.findByPassenger(player) ?: return player.userError("You're not riding the starship")
		if (player != starship.playerPilot) return player.userError("You're not the pilot of the starship")
		if (starship.type != StarshipType.JUMP_FREIGHTER) return player.userError("Only Jump Freighters can use the Freighter Cargo Unit!")
		if (!starship.contains(sign.x, sign.y, sign.z)) return

		FreighterCargoMenu(player, starship).openGui()
	}

	override fun MultiblockShape.buildStructure() {
		z(0) {
			y(0) {
				x(0).ironBlock()
			}
		}
	}
}
