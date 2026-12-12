package net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon

import net.horizonsend.ion.server.features.multiblock.shape.MultiblockShape
import net.horizonsend.ion.server.features.multiblock.type.DisplayNameMultilblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.SignlessStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.starship.active.ActiveStarship
import net.horizonsend.ion.server.features.starship.subsystem.weapon.primary.HeavyPlasmaCannonWeaponSubsystem
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.Vec3i
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import org.bukkit.block.BlockFace

object HeavyPlasmaCannonStarshipWeaponMultiblock : SignlessStarshipWeaponMultiblock<HeavyPlasmaCannonWeaponSubsystem>(), DisplayNameMultilblock {
	override val key: String = "heavy_plasma_cannon"
	override fun createSubsystem(starship: ActiveStarship, pos: Vec3i, face: BlockFace): HeavyPlasmaCannonWeaponSubsystem {
		return HeavyPlasmaCannonWeaponSubsystem(starship, pos, face)
	}

	override val displayName: Component
		get() = text("Heavy Plasma Cannon")
	override val description: Component
		get() = text("A high-power hard hitting starship weapon useful on smaller starships.")

	override fun MultiblockShape.buildStructure() {
		at(+0, +0, +0).ironBlock()
		at(+0, +0, +1).ironBlock()
		at(+0, +0, +2).furnace()
		at(+0, +0, +3).grindstone()
	}
}

