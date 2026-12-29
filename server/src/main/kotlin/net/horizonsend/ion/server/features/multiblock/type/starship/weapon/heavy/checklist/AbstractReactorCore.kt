package net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist

import net.horizonsend.ion.common.utils.text.plainText
import net.horizonsend.ion.server.features.multiblock.Multiblock
import net.horizonsend.ion.server.features.multiblock.shape.MultiblockShape
import net.horizonsend.ion.server.features.multiblock.type.DisplayNameMultilblock
import net.horizonsend.ion.server.features.starship.Starship
import net.horizonsend.ion.server.miscellaneous.utils.getBlockTypeSafe
import net.horizonsend.ion.server.miscellaneous.utils.getFacing
import org.bukkit.block.Sign
import org.bukkit.block.sign.Side

abstract class AbstractReactorCore(val core: MultiblockShape.RequirementBuilder.() -> Unit) : Multiblock(), DisplayNameMultilblock {
	override fun matchesUndetectedSign(sign: Sign): Boolean {
		return super.matchesUndetectedSign(sign) || sign.getSide(Side.FRONT).line(0).plainText().equals("[reactor]", ignoreCase = true)
	}

	// Used in Piloting checks to see if the reactor core is detected with the ship
	fun isDetectedWithShip(sign: Sign, starship: Starship): Boolean {
		val inward = sign.getFacing().oppositeFace
		val origin = getOriginLocation(sign)

		return shape.getLocations(inward).all { offset ->
			val (x, y, z) = origin + offset
			starship.contains(x, y, z) || getBlockTypeSafe(starship.world, x, y, z)?.isAir == true
		}
	}

	override fun MultiblockShape.buildStructure() {
		z(+0) {
			y(-1) {
				x(-1).anySlab()
				x(+0).anyStairs()
				x(+1).anySlab()
			}
			y(+0) {
				x(-2).anyStairs()
				x(-1).ironBlock()
				x(+0).redstoneBlock()
				x(+1).ironBlock()
				x(+2).anyStairs()
			}
			y(+1) {
				x(-2).ironBlock()
				x(-1).anyGlassPane()
				x(+0).anyGlass()
				x(+1).anyGlassPane()
				x(+2).ironBlock()
			}
			y(+2) {
				x(-2).anyStairs()
				x(-1).ironBlock()
				x(+0).redstoneBlock()
				x(+1).ironBlock()
				x(+2).anyStairs()
			}
			y(+3) {
				x(-1).anySlab()
				x(+0).anyStairs()
				x(+1).anySlab()
			}
		}
		z(+1) {
			y(-1) {
				x(-2).anySlab()
				x(-1).titaniumBlock()
				x(+0).anyStairs()
				x(+1).titaniumBlock()
				x(+2).anySlab()
			}
			y(+0) {
				x(-2).ironBlock()
				x(-1).emeraldBlock()
				x(+0).seaLantern()
				x(+1).emeraldBlock()
				x(+2).ironBlock()
			}
			y(+1) {
				x(-2).anyGlassPane()
				x(-1).seaLantern()
				x(+0).endRod()
				x(+1).seaLantern()
				x(+2).anyGlassPane()
			}
			y(+2) {
				x(-2).ironBlock()
				x(-1).emeraldBlock()
				x(+0).seaLantern()
				x(+1).emeraldBlock()
				x(+2).ironBlock()
			}
			y(+3) {
				x(-2).anySlab()
				x(-1).titaniumBlock()
				x(+0).anyStairs()
				x(+1).titaniumBlock()
				x(+2).anySlab()
			}
		}
		z(+2) {
			y(-1) {
				x(-2).anyStairs()
				x(-1).anyStairs()
				x(+0).anyGlass()
				x(+1).anyStairs()
				x(+2).anyStairs()
			}
			y(+0) {
				x(-2).ironBlock()
				x(-1).seaLantern()
				x(+0).grindstone()
				x(+1).seaLantern()
				x(+2).ironBlock()
			}
			y(+1) {
				x(-2).anyGlass()
				x(-1).endRod()
				x(+0).core()
				x(+1).endRod()
				x(+2).anyGlass()
			}
			y(+2) {
				x(-2).ironBlock()
				x(-1).seaLantern()
				x(+0).grindstone()
				x(+1).seaLantern()
				x(+2).ironBlock()
			}
			y(+3) {
				x(-2).anyStairs()
				x(-1).anyStairs()
				x(+0).anyGlass()
				x(+1).anyStairs()
				x(+2).anyStairs()
			}
		}
		z(+3) {
			y(-1) {
				x(-2).anySlab()
				x(-1).titaniumBlock()
				x(+0).anyStairs()
				x(+1).titaniumBlock()
				x(+2).anySlab()
			}
			y(+0) {
				x(-2).ironBlock()
				x(-1).emeraldBlock()
				x(+0).seaLantern()
				x(+1).emeraldBlock()
				x(+2).ironBlock()
			}
			y(+1) {
				x(-2).anyGlassPane()
				x(-1).seaLantern()
				x(+0).endRod()
				x(+1).seaLantern()
				x(+2).anyGlassPane()
			}
			y(+2) {
				x(-2).ironBlock()
				x(-1).emeraldBlock()
				x(+0).seaLantern()
				x(+1).emeraldBlock()
				x(+2).ironBlock()
			}
			y(+3) {
				x(-2).anySlab()
				x(-1).titaniumBlock()
				x(+0).anyStairs()
				x(+1).titaniumBlock()
				x(+2).anySlab()
			}
		}
		z(+4) {
			y(-1) {
				x(-1).anySlab()
				x(+0).anyStairs()
				x(+1).anySlab()
			}
			y(+0) {
				x(-2).anyStairs()
				x(-1).ironBlock()
				x(+0).redstoneBlock()
				x(+1).ironBlock()
				x(+2).anyStairs()
			}
			y(+1) {
				x(-2).ironBlock()
				x(-1).anyGlassPane()
				x(+0).anyGlass()
				x(+1).anyGlassPane()
				x(+2).ironBlock()
			}
			y(+2) {
				x(-2).anyStairs()
				x(-1).ironBlock()
				x(+0).redstoneBlock()
				x(+1).ironBlock()
				x(+2).anyStairs()
			}
			y(+3) {
				x(-1).anySlab()
				x(+0).anyStairs()
				x(+1).anySlab()
			}
		}
	}
}
abstract class AbstractMiniReactorCore(val core: MultiblockShape.RequirementBuilder.() -> Unit) : Multiblock(), DisplayNameMultilblock {
	override fun matchesUndetectedSign(sign: Sign): Boolean {
		return super.matchesUndetectedSign(sign) || sign.getSide(Side.FRONT).line(0).plainText().equals("[reactor]", ignoreCase = true)
	}

	override fun MultiblockShape.buildStructure() {
		z(2) {
			y(0) {
				x(1).ironBlock()
				x(0).sponge()
				x(-1).ironBlock()
			}
			y(1) {
				x(1).ironBlock()
				x(0).sponge()
				x(-1).ironBlock()
			}
		}
		z(1) {
			y(0) {
				x(1).titaniumBlock()
				x(0).sponge()
				x(-1).titaniumBlock()
			}
			y(1) {
				x(1).anyGlass()
				x(0).core()
				x(-1).anyGlass()
			}
		}
		z(0) {
			y(0) {
				x(1).anyStairs()
				x(0).redstoneBlock()
				x(-1).anyStairs()
			}
			y(1) {
				x(1).anyStairs()
				x(0).anyGlass()
				x(-1).anyStairs()
			}
		}
	}
}
