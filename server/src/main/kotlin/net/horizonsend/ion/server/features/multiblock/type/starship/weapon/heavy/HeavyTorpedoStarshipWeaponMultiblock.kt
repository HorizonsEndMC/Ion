package net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy

import net.horizonsend.ion.server.features.multiblock.shape.MultiblockShape
import net.horizonsend.ion.server.features.multiblock.type.DisplayNameMultilblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.SignlessStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.starship.active.ActiveStarship
import net.horizonsend.ion.server.features.starship.subsystem.weapon.secondary.HeavyTorpedoWeaponSubsystem
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.Vec3i
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import org.bukkit.block.BlockFace

object HeavyTorpedoStarshipWeaponMultiblock : SignlessStarshipWeaponMultiblock<HeavyTorpedoWeaponSubsystem>(), DisplayNameMultilblock {
	override val key: String = "heavy_torpedo"
	override fun createSubsystem(starship: ActiveStarship, pos: Vec3i, face: BlockFace): HeavyTorpedoWeaponSubsystem {
		return HeavyTorpedoWeaponSubsystem(starship, pos, face)
	}

	override val displayName: Component
		get() = text("Heavy Torpedo")
	override val description: Component
		get() = text("A heavy weapon with a heavy homing projectile.")

	override fun MultiblockShape.buildStructure() {
		at(+0, +0, +0).ironBlock()
		at(+0, +0, +1).ironBlock()
		at(+0, +0, +2).dispenser()
	}
}
