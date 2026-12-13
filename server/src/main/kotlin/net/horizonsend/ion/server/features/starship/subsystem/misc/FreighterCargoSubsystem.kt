package net.horizonsend.ion.server.features.starship.subsystem.misc

import net.horizonsend.ion.server.features.multiblock.type.starship.FreighterCargoMultiblock
import net.horizonsend.ion.server.features.starship.active.ActiveStarship
import net.horizonsend.ion.server.features.starship.subsystem.AbstractMultiblockSubsystem
import org.bukkit.block.Sign

class FreighterCargoSubsystem(starship: ActiveStarship, sign: Sign, multiblock: FreighterCargoMultiblock) :
	AbstractMultiblockSubsystem<FreighterCargoMultiblock>(starship, sign, multiblock)
