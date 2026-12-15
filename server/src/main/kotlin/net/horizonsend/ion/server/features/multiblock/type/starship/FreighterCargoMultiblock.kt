package net.horizonsend.ion.server.features.multiblock.type.starship

import net.horizonsend.ion.common.extensions.userError
import net.horizonsend.ion.server.core.registration.keys.CustomBlockKeys
import net.horizonsend.ion.server.features.multiblock.Multiblock
import net.horizonsend.ion.server.features.multiblock.shape.MultiblockShape
import net.horizonsend.ion.server.features.multiblock.type.DisplayNameMultilblock
import net.horizonsend.ion.server.features.multiblock.type.InteractableMultiblock
import net.horizonsend.ion.server.features.multiblock.util.PrepackagedPreset
import net.horizonsend.ion.server.features.starship.StarshipType
import net.horizonsend.ion.server.features.starship.active.ActiveStarships
import net.horizonsend.ion.server.gui.invui.economy.FreighterCargoMenu
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.RelativeFace
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import org.bukkit.block.Sign
import org.bukkit.block.data.Bisected
import org.bukkit.block.data.type.Stairs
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
		z(4) {
			y(-1) {
				x(-2).anyStairs(PrepackagedPreset.stairs(RelativeFace.BACKWARD, Bisected.Half.TOP, shape = Stairs.Shape.STRAIGHT))
				x(-1).netheriteCasing()
				x(0).netheriteCasing()
				x(1).netheriteCasing()
				x(2).anyStairs(PrepackagedPreset.stairs(RelativeFace.BACKWARD, Bisected.Half.TOP, shape = Stairs.Shape.STRAIGHT))
			}
			y(0) {
				x(-2).customBlock(CustomBlockKeys.ZIRCON_BLOCK.getValue())
				x(-1).netheriteCasing()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).netheriteCasing()
				x(2).customBlock(CustomBlockKeys.ZIRCON_BLOCK.getValue())
			}
			y(1) {
				x(-2).netheriteCasing()
				x(-1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(0).anyGlass()
				x(1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(2).netheriteCasing()
			}
			y(2) {
				x(-2).customBlock(CustomBlockKeys.ZIRCON_BLOCK.getValue())
				x(-1).netheriteCasing()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).netheriteCasing()
				x(2).customBlock(CustomBlockKeys.ZIRCON_BLOCK.getValue())
			}
			y(3) {
				x(-2).anyStairs(PrepackagedPreset.stairs(RelativeFace.BACKWARD, Bisected.Half.BOTTOM, shape = Stairs.Shape.STRAIGHT))
				x(-1).netheriteCasing()
				x(0).netheriteCasing()
				x(1).netheriteCasing()
				x(2).anyStairs(PrepackagedPreset.stairs(RelativeFace.BACKWARD, Bisected.Half.BOTTOM, shape = Stairs.Shape.STRAIGHT))
			}
		}
		z(3) {
			y(-1) {
				x(-2).netheriteCasing()
				x(-1).ironBlock()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).ironBlock()
				x(2).netheriteCasing()
			}
			y(0) {
				x(-2).netheriteCasing()
				x(-1).ironBlock()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).ironBlock()
				x(2).netheriteCasing()
			}
			y(1) {
				x(-2).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(-1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(0).anyGlass()
				x(1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(2).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
			}
			y(2) {
				x(-2).netheriteCasing()
				x(-1).ironBlock()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).ironBlock()
				x(2).netheriteCasing()
			}
			y(3) {
				x(-2).netheriteCasing()
				x(-1).ironBlock()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).ironBlock()
				x(2).netheriteCasing()
			}
		}
		z(2) {
			y(-1) {
				x(-2).netheriteCasing()
				x(-1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(0).anyGlass()
				x(1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(2).netheriteCasing()
			}
			y(0) {
				x(-2).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(-1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(0).anyGlass()
				x(1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(2).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
			}
			y(1) {
				x(-2).anyGlass()
				x(-1).anyGlass()
				x(0).seaLantern()
				x(1).anyGlass()
				x(2).anyGlass()
			}
			y(2) {
				x(-2).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(-1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(0).anyGlass()
				x(1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(2).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
			}
			y(3) {
				x(-2).netheriteCasing()
				x(-1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(0).anyGlass()
				x(1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(2).netheriteCasing()
			}
		}
		z(1) {
			y(-1) {
				x(-2).netheriteCasing()
				x(-1).ironBlock()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).ironBlock()
				x(2).netheriteCasing()
			}
			y(0) {
				x(-2).netheriteCasing()
				x(-1).ironBlock()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).ironBlock()
				x(2).netheriteCasing()
			}
			y(1) {
				x(-2).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(-1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(0).anyGlass()
				x(1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(2).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
			}
			y(2) {
				x(-2).netheriteCasing()
				x(-1).ironBlock()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).ironBlock()
				x(2).netheriteCasing()
			}
			y(3) {
				x(-2).netheriteCasing()
				x(-1).ironBlock()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).ironBlock()
				x(2).netheriteCasing()
			}
		}
		z(0) {
			y(-1) {
				x(-2).anyStairs(PrepackagedPreset.stairs(RelativeFace.FORWARD, Bisected.Half.TOP, shape = Stairs.Shape.STRAIGHT))
				x(-1).netheriteCasing()
				x(0).powerInput()
				x(1).netheriteCasing()
				x(2).anyStairs(PrepackagedPreset.stairs(RelativeFace.FORWARD, Bisected.Half.TOP, shape = Stairs.Shape.STRAIGHT))
			}
			y(0) {
				x(-2).customBlock(CustomBlockKeys.ZIRCON_BLOCK.getValue())
				x(-1).netheriteCasing()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).netheriteCasing()
				x(2).customBlock(CustomBlockKeys.ZIRCON_BLOCK.getValue())
			}
			y(1) {
				x(-2).netheriteCasing()
				x(-1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(0).anyGlass()
				x(1).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(2).netheriteCasing()
			}
			y(2) {
				x(-2).customBlock(CustomBlockKeys.ZIRCON_BLOCK.getValue())
				x(-1).netheriteCasing()
				x(0).customBlock(CustomBlockKeys.VANADIUM_BLOCK.getValue())
				x(1).netheriteCasing()
				x(2).customBlock(CustomBlockKeys.ZIRCON_BLOCK.getValue())
			}
			y(3) {
				x(-2).anyStairs(PrepackagedPreset.stairs(RelativeFace.FORWARD, Bisected.Half.BOTTOM, shape = Stairs.Shape.STRAIGHT))
				x(-1).netheriteCasing()
				x(0).netheriteCasing()
				x(1).netheriteCasing()
				x(2).anyStairs(PrepackagedPreset.stairs(RelativeFace.FORWARD, Bisected.Half.BOTTOM, shape = Stairs.Shape.STRAIGHT))
			}
		}
	}
}
