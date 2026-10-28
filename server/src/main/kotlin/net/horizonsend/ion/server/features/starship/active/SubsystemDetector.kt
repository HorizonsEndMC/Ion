package net.horizonsend.ion.server.features.starship.active

import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.horizonsend.ion.common.database.schema.Cryopod
import net.horizonsend.ion.common.extensions.userError
import net.horizonsend.ion.common.utils.text.plainText
import net.horizonsend.ion.server.configuration.ConfigurationFiles
import net.horizonsend.ion.server.features.economy.chestshops.ChestShops
import net.horizonsend.ion.server.features.multiblock.MultiblockAccess
import net.horizonsend.ion.server.features.multiblock.MultiblockRegistration
import net.horizonsend.ion.server.features.multiblock.type.defense.passive.areashield.AreaShield
import net.horizonsend.ion.server.features.multiblock.type.drills.DrillMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.AbstractMagazineMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.CryoPodMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.FuelTankMultiblock
import net.horizonsend.ion.server.features.multiblock.type.particleshield.BoxShieldMultiblock
import net.horizonsend.ion.server.features.multiblock.type.particleshield.BubbleShieldMultiblock
import net.horizonsend.ion.server.features.multiblock.type.particleshield.EventShieldMultiblock
import net.horizonsend.ion.server.features.multiblock.type.particleshield.SphereShieldMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.FreighterCargoMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.IndustrialInvulnerabilityUnitMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.LandingGearMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.SubsystemMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.BargeReactorMultiBlock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.BattleCruiserReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.CruiserReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.FauxReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.MiniFauxReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.gravitywell.DisruptorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.gravitywell.GravityWellMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.hyperdrive.HyperdriveMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.navigationcomputer.JumpBeaconMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.navigationcomputer.JumpFieldGeneratorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.navigationcomputer.NavigationComputerMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.SignlessStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.AbstractCommandBurstMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.LargeReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.MediumReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.MiniReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.SmallReactorMultiblock
import net.horizonsend.ion.server.features.starship.StarshipType
import net.horizonsend.ion.server.features.starship.control.signs.StarshipSigns
import net.horizonsend.ion.server.features.starship.subsystem.DirectionalSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.StarshipSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.checklist.BargeReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.checklist.BattlecruiserReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.checklist.CruiserReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.checklist.FauxReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.checklist.MiniatureFauxReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.checklist.FuelTankSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.checklist.LargeReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.checklist.MediumReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.checklist.MiniReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.checklist.SmallReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.CryopodSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.DisruptorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.GravityWellSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.HyperdriveSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.FreighterCargoSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.IndustrialInvulnerabilityUnitSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.JumpBeaconSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.JumpFieldGeneratorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.MagazineSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.MiningLaserSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.NavCompSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.misc.PlanetDrillSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.reactor.ReactorSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.shield.BoxShieldSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.shield.BubbleShieldSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.shield.EventShieldSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.shield.SphereShieldSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.thruster.ThrusterSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.thruster.ThrusterType
import net.horizonsend.ion.server.features.starship.subsystem.weapon.BalancedWeaponSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.weapon.FiredSubsystem
import net.horizonsend.ion.server.features.starship.subsystem.weapon.interfaces.PermissionWeaponSubsystem
import net.horizonsend.ion.server.miscellaneous.utils.CARDINAL_BLOCK_FACES
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.Vec3i
import net.horizonsend.ion.server.miscellaneous.utils.front
import net.horizonsend.ion.server.miscellaneous.utils.getFacing
import net.horizonsend.ion.server.miscellaneous.utils.isFroglight
import net.horizonsend.ion.server.miscellaneous.utils.isSign
import net.horizonsend.ion.server.miscellaneous.utils.isWallSign
import net.kyori.adventure.audience.Audience
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.BlockFace.NORTH
import org.bukkit.block.HangingSign
import org.bukkit.block.Sign
import org.bukkit.block.data.Directional
import java.util.LinkedList
import java.util.Locale

object SubsystemDetector {
	fun detectSubsystems(feedbackDestination: Audience, starship: ActiveControlledStarship) {
		// these has to be queued for after the loop so things like the bounds are detected first,
		// and so they are detected in the right order, e.g. weapons before weapon sets/signs
		val potentialThrusterBlocks = LinkedList<Block>()
		val potentialWeaponBlocks = LinkedList<Block>()
		val potentialSignBlocks = LinkedList<Block>()
		val potentialLandingGearBlocks = LinkedList<Block>()
		val potentialDirectionBlocks = LinkedList<Block>()

		starship.iterateBlocks { x, y, z ->
			val block = starship.world.getBlockAt(x, y, z)
			val type = block.type

			if (type.isSign) potentialSignBlocks.add(block)

			potentialWeaponBlocks.add(block)

			if (
				type == Material.GLOWSTONE ||
				type == Material.REDSTONE_LAMP ||
				type == Material.SEA_LANTERN ||
				type == Material.MAGMA_BLOCK ||
				type.isFroglight ||
				type == Material.SHROOMLIGHT
			) {
				potentialThrusterBlocks += block
			}

			if (type == Material.OBSERVER) potentialLandingGearBlocks.add(block)
			if (type == Material.LECTERN) potentialDirectionBlocks.add(block)
		}

		val oversizeModifier = if (starship.initialBlockCount > starship.type.maxSize) ReactorSubsystem.OVERSIZE_POWER_PENALTY else 1.0
		starship.reactor = ReactorSubsystem(starship, oversizeModifier)
		starship.subsystems += starship.reactor

		for (block in potentialThrusterBlocks) {
			detectThruster(starship, block)
		}
		for (block in potentialWeaponBlocks) {
			detectWeapon(feedbackDestination, starship, block)
		}
		for (block in potentialLandingGearBlocks) {
			detectLandingGear(starship, block)
		}
		for (block in potentialDirectionBlocks) {
			detectDirectionOverride(starship, block)
		}

		// Create entities for the subsystems before the nodes are checked
		processMultiblockEntities(starship)

		for (block in potentialSignBlocks) {
			try {
				detectSign(starship, block)
			} catch (_: NumberFormatException) {
				feedbackDestination.userError("Box shield at ${Vec3i(block.location)} could not be parsed!")
				continue
			}
		}

		filterSubsystems(starship)

		// Do this after all subsystems are detected so that they can be captured
		if (ConfigurationFiles.featureFlags().customTurrets) {
			starship.customTurrets.forEach { it.detectTurret() }

			// Detect if any turrets share blocks
			if (starship.customTurrets.any { turret1 -> starship.customTurrets.minus(turret1).any { turret2 -> turret1.blocks.intersect(LongOpenHashSet(turret2.blocks)).isNotEmpty() } }) {
				throw ActiveStarshipFactory.StarshipActivationException("Custom turrets share blocks!")
			}
		}
	}

	private fun detectSign(starship: ActiveControlledStarship, block: Block) {
		val sign = block.state as Sign

		if (ChestShops.getShop(sign) != null) {
			throw ActiveStarshipFactory.StarshipActivationException("Starships cannot fly with chest shops!")
		}

		val multiblock = MultiblockAccess.getFast(sign)
		if (multiblock is AreaShield) {
			throw ActiveStarshipFactory.StarshipActivationException("Starships cannot fly with area shields!")
		}

		if (sign.front().line(0).plainText().lowercase(Locale.getDefault()).contains("map")) {
			StarshipSigns.MAP.onStarshipPilot(starship, sign)
		}

		if (sign.front().line(0).plainText().lowercase(Locale.getDefault()).contains("radar")) {
			StarshipSigns.RADAR.onStarshipPilot(starship, sign)
		}

		if (sign.type.isWallSign && sign.front().line(0).plainText().lowercase(Locale.getDefault()).contains("node")) {
			val inwardFace = sign.getFacing().oppositeFace
			val location = sign.block.getRelative(inwardFace).location
			val pos = Vec3i(location)
			val weaponSubsystems = starship.subsystems
				.filterIsInstance<FiredSubsystem>()
				.filter { it.pos == pos }

			for (weaponSubsystem in weaponSubsystems) {
				val nodes = sign.front().lines().map { component -> component.plainText() }.slice(1..3)
					.filter { it.isNotEmpty() }
					.map { it.lowercase(Locale.getDefault()) }

				for (node in nodes) {
					starship.weaponSets[node].add(weaponSubsystem)
				}
			}
			return
		}

		if (multiblock == null) return

		if (!multiblock.signMatchesStructure(sign)) return

		when (multiblock) {
			is SphereShieldMultiblock -> {
				starship.subsystems += SphereShieldSubsystem(starship, sign, multiblock)
			}

			is EventShieldMultiblock -> {
				if (starship.playerPilot?.hasPermission("ion.core.eventship") == false) return
				starship.subsystems += EventShieldSubsystem(starship, sign)
			}

			is JumpFieldGeneratorMultiblock -> {
				starship.subsystems += JumpFieldGeneratorSubsystem(starship,sign, multiblock)
			}

			is JumpBeaconMultiblock -> {
				starship.subsystems += JumpBeaconSubsystem(starship, sign, multiblock)
			}

			is BoxShieldMultiblock -> {
				starship.subsystems += BoxShieldSubsystem(starship, sign, multiblock)
			}

			is BubbleShieldMultiblock -> {
				starship.subsystems += BubbleShieldSubsystem(starship, sign, multiblock)
			}

			is BattleCruiserReactorMultiblock -> {
				starship.subsystems += BattlecruiserReactorSubsystem(starship, sign, multiblock)
			}

			is CruiserReactorMultiblock -> {
				starship.subsystems += CruiserReactorSubsystem(starship, sign, multiblock)
			}

			is MiniReactorMultiblock -> {
				starship.subsystems += MiniReactorSubsystem(starship, sign, multiblock)
			}

			is SmallReactorMultiblock -> {
				starship.subsystems += SmallReactorSubsystem(starship, sign, multiblock)
			}

			is MediumReactorMultiblock -> {
				starship.subsystems += MediumReactorSubsystem(starship, sign, multiblock)
			}

			is LargeReactorMultiblock -> {
				starship.subsystems += LargeReactorSubsystem(starship, sign, multiblock)
			}

			is BargeReactorMultiBlock -> {
				starship.subsystems += BargeReactorSubsystem(starship, sign, multiblock)
			}

			is FauxReactorMultiblock -> {
				starship.subsystems += FauxReactorSubsystem(starship, sign, multiblock)
			}

			is MiniFauxReactorMultiblock -> {
				starship.subsystems += MiniatureFauxReactorSubsystem(starship, sign, multiblock)
			}

			is FuelTankMultiblock -> {
				starship.subsystems += FuelTankSubsystem(starship, sign, multiblock)
			}

			is HyperdriveMultiblock -> {
				starship.subsystems += HyperdriveSubsystem(starship, sign, multiblock)
			}

			is NavigationComputerMultiblock -> {
				starship.subsystems += NavCompSubsystem(starship, sign, multiblock)
			}

			is AbstractMagazineMultiblock -> {
				starship.subsystems += MagazineSubsystem(starship, sign, multiblock)
			}

			is DrillMultiblock -> {
				starship.drillCount++
				starship.subsystems += PlanetDrillSubsystem(starship, sign, multiblock)
			}

			is CryoPodMultiblock -> {
				val cryo = Cryopod[Vec3i(sign.location), sign.world.name] ?: return
				starship.subsystems += CryopodSubsystem(starship, sign, multiblock, cryo)
			}

			is DisruptorMultiblock -> {
				starship.subsystems += DisruptorSubsystem(starship, sign, multiblock)
			}

			is GravityWellMultiblock -> {
				starship.subsystems += GravityWellSubsystem(starship, sign, multiblock)
			}

			is IndustrialInvulnerabilityUnitMultiblock -> {
				starship.subsystems += IndustrialInvulnerabilityUnitSubsystem(starship, sign, multiblock)
			}

			is FreighterCargoMultiblock -> {
				if (starship.type != StarshipType.JUMP_FREIGHTER) {
					throw ActiveStarshipFactory.StarshipActivationException("Freighter Cargo Units can only be used on Jump Freighters!")
				}

				starship.subsystems += FreighterCargoSubsystem(starship, sign, multiblock)
			}

			is AbstractCommandBurstMultiblock -> {
				detectCommandBurst(starship, sign, multiblock)
			}
		}
	}

	private fun processMultiblockEntities(starship: ActiveControlledStarship) {
		for ((_, entity) in starship.multiblockManager.getAllMultiblockEntities()) {
			if (!entity.isIntact(true)) continue

			if (entity is MiningLaserMultiblock.MiningLaserMultiblockEntity) {
				starship.subsystems += MiningLaserSubsystem(starship, entity)
			}
		}
	}

	private fun detectThruster(starship: ActiveControlledStarship, block: Block) {
		for (face in CARDINAL_BLOCK_FACES) {
			val thrusterType: ThrusterType = ThrusterType.entries
				.firstOrNull { it.matchesStructure(starship, block.x, block.y, block.z, face) }
				?: continue
			val pos = Vec3i(block.x, block.y, block.z)
			starship.subsystems += ThrusterSubsystem(starship, pos, face, thrusterType)
		}
	}

	private fun detectWeapon(feedbackDestination: Audience, starship: ActiveControlledStarship, block: Block) {
		for (face: BlockFace in CARDINAL_BLOCK_FACES) {
			val multiblock = getWeaponMultiblock(block, face) ?: continue

			val pos = Vec3i(block.location)

			val subsystem = multiblock.createSubsystem(starship, pos, face)

			if (subsystem is PermissionWeaponSubsystem && starship.playerPilot?.hasPermission(subsystem.permission) == false) {
				throw ActiveStarshipFactory.StarshipActivationException("You don't have permission ${subsystem.permission} to use ${subsystem::class.simpleName}")
			}

			if (isDuplicate(starship, subsystem)) {
				continue
			}

			if (subsystem is BalancedWeaponSubsystem<*> && !subsystem.canCreateSubsystem()) {
//				feedbackDestination.userError("Could not create subsystem ${subsystem.name}!") TODO wait for preference system
				continue
			}

			starship.subsystems += subsystem
		}
	}

	private fun detectCommandBurst(starship: ActiveStarship, sign: Sign, multiblock: AbstractCommandBurstMultiblock) {
		val subsystem = multiblock.createSubsystem(starship, sign, multiblock)

		if (isDuplicate(starship, subsystem)) return
		if (!subsystem.canCreateSubsystem()) return

		starship.subsystems += subsystem
	}

	private fun detectLandingGear(starship: ActiveControlledStarship, block: Block) {
		val matches = LandingGearMultiblock.blockMatchesStructure(block, NORTH)

		if (!matches) return

		starship.subsystems += LandingGearMultiblock.createSubsystem(starship, Vec3i(block.location), NORTH)
	}

	private fun detectDirectionOverride(starship: ActiveControlledStarship, block: Block) {
		// lectern "facing" is the direction that the book faces
		if (block.getRelative(BlockFace.DOWN).type == Material.JUKEBOX) {
			val data = block.blockData as? Directional ?: return
			starship.forwardOverride = data.facing.oppositeFace
		}
	}

	private fun isDuplicate(starship: ActiveControlledStarship, subsystem: StarshipSubsystem): Boolean {
		return subsystem is DirectionalSubsystem && starship.subsystems
			.filterIsInstance<FiredSubsystem>()
			.filter { it.pos == subsystem.pos }
			.filterIsInstance<DirectionalSubsystem>()
			.any { it.face == subsystem.face }
	}

	private fun getWeaponMultiblock(block: Block, face: BlockFace): SubsystemMultiblock<*>? {
		return when {
			// Don't check the state unless necessary
			block.type.isSign && block.state is Sign && block.state !is HangingSign -> getSignWeaponMultiblock(block, face)
			else -> getSignlessStarshipWeaponMultiblock(block, face)
		}
	}

	private fun getSignWeaponMultiblock(block: Block, face: BlockFace): SubsystemMultiblock<*>? {
		val sign = block.state as Sign

		// avoid duplicates
		if (sign.getFacing() != face) {
			return null
		}

		val multiblock = MultiblockAccess.getStored(sign)

		if (multiblock !is SubsystemMultiblock<*>) {
			return null
		}

		return multiblock
	}

	private fun getSignlessStarshipWeaponMultiblock(block: Block, face: BlockFace): SubsystemMultiblock<*>? {
		return MultiblockRegistration.getAllMultiblocks()
			.filterIsInstance<SignlessStarshipWeaponMultiblock<*>>()
			.firstOrNull { it.blockMatchesStructure(block, face) }
	}

	private fun filterSubsystems(starship: ActiveControlledStarship) {
		starship.subsystems.filterIsInstanceTo(starship.shields)
		starship.subsystems.filterIsInstanceTo(starship.weapons)
		starship.subsystems.filterIsInstanceTo(starship.turrets)
		starship.subsystems.filterIsInstanceTo(starship.hyperdrives)
		starship.subsystems.filterIsInstanceTo(starship.navComps)
		starship.subsystems.filterIsInstanceTo(starship.thrusters)
		starship.subsystems.filterIsInstanceTo(starship.magazines)
		starship.subsystems.filterIsInstanceTo(starship.gravityWells)
		starship.subsystems.filterIsInstanceTo(starship.industrialInvulnerabilityUnits)
		starship.subsystems.filterIsInstanceTo(starship.warpDisruptors)
		starship.subsystems.filterIsInstanceTo(starship.jumpBeacons)
		starship.subsystems.filterIsInstanceTo(starship.jumpFieldGenerators)
		starship.subsystems.filterIsInstanceTo(starship.drills)
		starship.subsystems.filterIsInstanceTo(starship.fuelTanks)
		starship.subsystems.filterIsInstanceTo(starship.customTurrets)
		starship.subsystems.filterIsInstanceTo(starship.commandBursts)
	}
}
