package net.horizonsend.ion.server.features.multiblock

import com.google.common.collect.Multimap
import net.horizonsend.ion.server.configuration.ConfigurationFiles
import net.horizonsend.ion.server.core.IonServerComponent
import net.horizonsend.ion.server.features.multiblock.type.ammo.AmmoLoaderMultiblock
import net.horizonsend.ion.server.features.multiblock.type.ammo.MissileLoaderMultiblock
import net.horizonsend.ion.server.features.multiblock.type.ammo.StandardAmmoPressMultiblock
import net.horizonsend.ion.server.features.multiblock.type.defense.active.AntiAirCannonBaseMultiblock
import net.horizonsend.ion.server.features.multiblock.type.defense.active.AntiAirCannonTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.defense.passive.areashield.AreaShield10
import net.horizonsend.ion.server.features.multiblock.type.defense.passive.areashield.AreaShield20
import net.horizonsend.ion.server.features.multiblock.type.defense.passive.areashield.AreaShield30
import net.horizonsend.ion.server.features.multiblock.type.defense.passive.areashield.AreaShield5
import net.horizonsend.ion.server.features.multiblock.type.defense.passive.areashield.AreaShield70
import net.horizonsend.ion.server.features.multiblock.type.dockingtube.ConnectedDockingTubeMultiblock
import net.horizonsend.ion.server.features.multiblock.type.dockingtube.DisconnectedDockingTubeMultiblock
import net.horizonsend.ion.server.features.multiblock.type.drills.DrillMultiblockTier1
import net.horizonsend.ion.server.features.multiblock.type.drills.DrillMultiblockTier1Mirrored
import net.horizonsend.ion.server.features.multiblock.type.drills.DrillMultiblockTier2
import net.horizonsend.ion.server.features.multiblock.type.drills.DrillMultiblockTier2Mirrored
import net.horizonsend.ion.server.features.multiblock.type.drills.DrillMultiblockTier3
import net.horizonsend.ion.server.features.multiblock.type.drills.DrillMultiblockTier3Mirrored
import net.horizonsend.ion.server.features.multiblock.type.economy.BazaarTerminalMultiblock
import net.horizonsend.ion.server.features.multiblock.type.economy.RemoteSellerMultiblock
import net.horizonsend.ion.server.features.multiblock.type.farming.harvester.HarvesterMultiblockTier1
import net.horizonsend.ion.server.features.multiblock.type.farming.harvester.HarvesterMultiblockTier2
import net.horizonsend.ion.server.features.multiblock.type.farming.harvester.HarvesterMultiblockTier3
import net.horizonsend.ion.server.features.multiblock.type.farming.planter.PlanterMultiblockTier1
import net.horizonsend.ion.server.features.multiblock.type.farming.planter.PlanterMultiblockTier2
import net.horizonsend.ion.server.features.multiblock.type.farming.planter.PlanterMultiblockTier3
import net.horizonsend.ion.server.features.multiblock.type.fluid.CanisterUnloaderMultiblock
import net.horizonsend.ion.server.features.multiblock.type.fluid.CanisterVentMultiblock
import net.horizonsend.ion.server.features.multiblock.type.fluid.ChemicalProcessorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.fluid.GasPowerPlantMultiblock
import net.horizonsend.ion.server.features.multiblock.type.fluid.PumpMultiblock
import net.horizonsend.ion.server.features.multiblock.type.fluid.collector.CanisterGasCollectorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.fluid.storage.BasicFluidStorageTankMultiblock
import net.horizonsend.ion.server.features.multiblock.type.industry.CentrifugeMultiblock
import net.horizonsend.ion.server.features.multiblock.type.industry.CircuitfabMultiblock
import net.horizonsend.ion.server.features.multiblock.type.industry.CompressorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.industry.CoreForgeMultiblock
import net.horizonsend.ion.server.features.multiblock.type.industry.DehydratorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.industry.FabricatorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.industry.FermenterMultiblock
import net.horizonsend.ion.server.features.multiblock.type.industry.GasFurnaceMultiblock
import net.horizonsend.ion.server.features.multiblock.type.industry.PlatePressMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.AirlockMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.CryoPodMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.DecomposerMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.DisposalMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.DisposalMultiblockMirrored
import net.horizonsend.ion.server.features.multiblock.type.misc.ExpandableAirlock
import net.horizonsend.ion.server.features.multiblock.type.misc.FuelTankMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.ItemSplitterMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.LargeTractorBeamMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.MagazineMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.MagazineMultiblockMirrored
import net.horizonsend.ion.server.features.multiblock.type.misc.MediumTractorBeamMultiblock
import net.horizonsend.ion.server.features.multiblock.type.misc.MobDefender
import net.horizonsend.ion.server.features.multiblock.type.misc.TractorBeamMultiblock
import net.horizonsend.ion.server.features.multiblock.type.particleshield.BoxShieldMultiblock
import net.horizonsend.ion.server.features.multiblock.type.particleshield.BubbleShieldMultiblock
import net.horizonsend.ion.server.features.multiblock.type.particleshield.EventShieldMultiblock
import net.horizonsend.ion.server.features.multiblock.type.particleshield.ShieldMultiblockClass08Left
import net.horizonsend.ion.server.features.multiblock.type.particleshield.ShieldMultiblockClass08Right
import net.horizonsend.ion.server.features.multiblock.type.particleshield.ShieldMultiblockClass08i
import net.horizonsend.ion.server.features.multiblock.type.particleshield.ShieldMultiblockClass20
import net.horizonsend.ion.server.features.multiblock.type.particleshield.ShieldMultiblockClass30
import net.horizonsend.ion.server.features.multiblock.type.particleshield.ShieldMultiblockClass65
import net.horizonsend.ion.server.features.multiblock.type.particleshield.ShieldMultiblockClass85
import net.horizonsend.ion.server.features.multiblock.type.power.CreativePowerSinkMultiblock
import net.horizonsend.ion.server.features.multiblock.type.power.CreativePowerSourceMultiblock
import net.horizonsend.ion.server.features.multiblock.type.power.charger.ChargerMultiblockTier1
import net.horizonsend.ion.server.features.multiblock.type.power.charger.ChargerMultiblockTier2
import net.horizonsend.ion.server.features.multiblock.type.power.charger.ChargerMultiblockTier3
import net.horizonsend.ion.server.features.multiblock.type.power.generator.GeneratorMultiblockTier1
import net.horizonsend.ion.server.features.multiblock.type.power.generator.GeneratorMultiblockTier2
import net.horizonsend.ion.server.features.multiblock.type.power.generator.GeneratorMultiblockTier3
import net.horizonsend.ion.server.features.multiblock.type.power.powerfurnace.PowerFurnaceMultiblockTier1
import net.horizonsend.ion.server.features.multiblock.type.power.powerfurnace.PowerFurnaceMultiblockTier2
import net.horizonsend.ion.server.features.multiblock.type.power.powerfurnace.PowerFurnaceMultiblockTier3
import net.horizonsend.ion.server.features.multiblock.type.power.storage.PowerBankMultiblockTier1
import net.horizonsend.ion.server.features.multiblock.type.power.storage.PowerBankMultiblockTier2
import net.horizonsend.ion.server.features.multiblock.type.power.storage.PowerBankMultiblockTier3
import net.horizonsend.ion.server.features.multiblock.type.power.storage.PowerCellMultiblock
import net.horizonsend.ion.server.features.multiblock.type.printer.ArmorPrinterMultiblock
import net.horizonsend.ion.server.features.multiblock.type.printer.ArmorPrinterMultiblockMirrored
import net.horizonsend.ion.server.features.multiblock.type.printer.CarbonPrinterMultiblock
import net.horizonsend.ion.server.features.multiblock.type.printer.CarbonPrinterMultiblockMirrored
import net.horizonsend.ion.server.features.multiblock.type.printer.CarbonProcessorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.printer.GlassPrinterMultiblock
import net.horizonsend.ion.server.features.multiblock.type.printer.GlassPrinterMultiblockMirrored
import net.horizonsend.ion.server.features.multiblock.type.printer.TechnicalPrinterMultiblock
import net.horizonsend.ion.server.features.multiblock.type.printer.TechnicalPrinterMultiblockMirrored
import net.horizonsend.ion.server.features.multiblock.type.processing.autocrafter.AutoCrafterMultiblockTier1
import net.horizonsend.ion.server.features.multiblock.type.processing.autocrafter.AutoCrafterMultiblockTier1Mirrored
import net.horizonsend.ion.server.features.multiblock.type.processing.autocrafter.AutoCrafterMultiblockTier2
import net.horizonsend.ion.server.features.multiblock.type.processing.autocrafter.AutoCrafterMultiblockTier2Mirrored
import net.horizonsend.ion.server.features.multiblock.type.processing.autocrafter.AutoCrafterMultiblockTier3
import net.horizonsend.ion.server.features.multiblock.type.processing.autocrafter.AutoCrafterMultiblockTier3Mirrored
import net.horizonsend.ion.server.features.multiblock.type.processing.automason.AutoMasonMultiblock
import net.horizonsend.ion.server.features.multiblock.type.shipfactory.AdvancedShipFactoryParent
import net.horizonsend.ion.server.features.multiblock.type.shipfactory.AdvancedShipFactoryParent.AdvancedShipFactoryMultiblock
import net.horizonsend.ion.server.features.multiblock.type.shipfactory.ShipFactoryMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.FreighterCargoMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.HornMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.IndustrialInvulnerabilityUnitMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.LandingGearMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.OdometerMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.BargeReactorMultiBlock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.BattleCruiserReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.CruiserReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.FauxReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.LargeReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.MediumReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.MiniReactorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.ShieldCommandBurstMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.SkirmishCommandBurstMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.checklist.SmallReactorMultiblock
// import net.horizonsend.ion.server.features.multiblock.type.starship.gravitywell.AmplifiedGravityWellMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.gravitywell.DisruptorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.gravitywell.InterdictionWellMultiblock
// import net.horizonsend.ion.server.features.multiblock.type.starship.gravitywell.StandardGravityWellMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.hyperdrive.HyperHyperDrive
import net.horizonsend.ion.server.features.multiblock.type.starship.hyperdrive.HyperdriveMultiblockClass1
import net.horizonsend.ion.server.features.multiblock.type.starship.hyperdrive.HyperdriveMultiblockClass2
import net.horizonsend.ion.server.features.multiblock.type.starship.hyperdrive.HyperdriveMultiblockClass3
import net.horizonsend.ion.server.features.multiblock.type.starship.hyperdrive.HyperdriveMultiblockClass4
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier1Bottom
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier1BottomMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier1Side
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier1SideMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier1Top
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier1TopMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier2Bottom
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier2BottomMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier2Side
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier2SideMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier2Top
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier2TopMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier3Bottom
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier3BottomMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier3Side
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier3SideMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier3Top
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier3TopMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier4Bottom
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier4BottomMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier4Side
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier4SideMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier4Top
import net.horizonsend.ion.server.features.multiblock.type.starship.mininglasers.MiningLaserMultiblockTier4TopMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.navigationcomputer.HorizontalNavigationComputerMultiblockAdvanced
import net.horizonsend.ion.server.features.multiblock.type.starship.navigationcomputer.JumpBeaconMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.navigationcomputer.JumpFieldGeneratorMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.navigationcomputer.NavigationComputerMultiblockBasic
import net.horizonsend.ion.server.features.multiblock.type.starship.navigationcomputer.VerticalNavigationComputerMultiblockAdvanced
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon.ArtilleryStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon.BottomLightMissileLauncherStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon.HeavyLogisticsCannonMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon.InterceptorCannonStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon.LaserCannonStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon.LightLogisticsCannonMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon.PlasmaCannonStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon.PulseCannonStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon.ScramblerStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.cannon.TopLightMissileLauncherStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.BottomAutocannonMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.BottomRapidHeavyMissileLauncherMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.CapitalBeamStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.CthulhuBeamStarshipWeaponMultiblockBottom
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.CthulhuBeamStarshipWeaponMultiblockSide
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.CthulhuBeamStarshipWeaponMultiblockTop
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.FlamethrowerStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.GazeStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.HeavyNeutralizerStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.MiniPhaserStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.PumpkinCannonStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.SkullThrowerStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.SonicMissileWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.TopAutocannonMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.event.TopRapidHeavyMissileLauncherMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.AIHeavyLaserStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.AIPhaserStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.BottomArsenalStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.BottomSwarmMissileStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.BottomThermonuclearMissileWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.DoomsdayDeviceWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.DownwardRocketStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.HeavyLaserStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.HorizontalRocketStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.HorizontalSwarmMissileStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.NeutralizerStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.PhaserStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.AdvancedProbeStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.AdvancedProbeStarshipWeaponMultiblockMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.VerticalAdvancedProbeStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.VerticalAdvancedProbeStarshipWeaponMultiblockMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.ProbeStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.ProbeStarshipWeaponMultiblockMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.VerticalProbeStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.VerticalProbeStarshipWeaponMultiblockMirrored
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.TopArsenalStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.TopSwarmMissileStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.TopThermonuclearMissileWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.TorpedoStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.UpwardRocketStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.WebifierStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.CapitalShieldCommandBurstMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.CapitalSkirmishCommandBurstMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.heavy.EMPMissileStarshipWeaponMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.misc.PointDefenseStarshipWeaponMultiblockBottom
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.misc.PointDefenseStarshipWeaponMultiblockSide
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.misc.PointDefenseStarshipWeaponMultiblockTop
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.BottomACAPTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.BottomAssaultTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.BottomGaussCannonMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.BottomHeavyTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.BottomIonTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.BottomLightTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.BottomQuadTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.BottomTriTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.CustomTurretBaseMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.TopACAPTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.TopAssaultTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.TopGaussCannonMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.TopHeavyTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.TopIonTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.TopLightTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.TopQuadTurretMultiblock
import net.horizonsend.ion.server.features.multiblock.type.starship.weapon.turret.TopTriTurretMultiblock
import net.horizonsend.ion.server.miscellaneous.utils.multimapOf

object MultiblockRegistration : IonServerComponent() {
	private val multiblocks: MutableMap<String, Multiblock> = mutableMapOf()

	/**
	 * The multiblocks grouped by their sign text.
	 *
	 * E.g. powerbank would contain all tiers of Power Banks
	 **/
	val byDetectionName : Multimap<String, Multiblock> = multimapOf()

	override fun onEnable() {
		initMultiblocks()
		sortMultiblocks()

		log.info("Loaded ${multiblocks.size} multiblocks")
	}

	private fun initMultiblocks() {
		// Power
		registerMultiblock(PowerBankMultiblockTier1)
		registerMultiblock(PowerBankMultiblockTier2)
		registerMultiblock(PowerBankMultiblockTier3)
		registerMultiblock(PowerBankMultiblockTier1, "NewPowerBankMultiblockTier1") //TODO testing only - remove on live
		registerMultiblock(PowerBankMultiblockTier2, "NewPowerBankMultiblockTier2") //TODO testing only - remove on live
		registerMultiblock(PowerBankMultiblockTier3, "NewPowerBankMultiblockTier3") //TODO testing only - remove on live
		registerMultiblock(PowerCellMultiblock)

		registerMultiblock(CreativePowerSourceMultiblock)
		registerMultiblock(CreativePowerSinkMultiblock)

		registerMultiblock(ChargerMultiblockTier1)
		registerMultiblock(ChargerMultiblockTier2)
		registerMultiblock(ChargerMultiblockTier3)

		registerMultiblock(DrillMultiblockTier1)
		registerMultiblock(DrillMultiblockTier1Mirrored)
		registerMultiblock(DrillMultiblockTier2)
		registerMultiblock(DrillMultiblockTier2Mirrored)
		registerMultiblock(DrillMultiblockTier3)
		registerMultiblock(DrillMultiblockTier3Mirrored)

		registerMultiblock(PlanterMultiblockTier1)
		registerMultiblock(PlanterMultiblockTier2)
		registerMultiblock(PlanterMultiblockTier3)
		registerMultiblock(HarvesterMultiblockTier1)
		registerMultiblock(HarvesterMultiblockTier2)
		registerMultiblock(HarvesterMultiblockTier3)

		registerMultiblock(DisposalMultiblock)
		registerMultiblock(DisposalMultiblockMirrored)

		registerMultiblock(AutoCrafterMultiblockTier1)
		registerMultiblock(AutoCrafterMultiblockTier1Mirrored)
		registerMultiblock(AutoCrafterMultiblockTier2)
		registerMultiblock(AutoCrafterMultiblockTier2Mirrored)
		registerMultiblock(AutoCrafterMultiblockTier3)
		registerMultiblock(AutoCrafterMultiblockTier3Mirrored)
		registerMultiblock(CoreForgeMultiblock)

		registerMultiblock(PowerFurnaceMultiblockTier1)
		registerMultiblock(PowerFurnaceMultiblockTier2)
		registerMultiblock(PowerFurnaceMultiblockTier3)

		registerMultiblock(GeneratorMultiblockTier1)
		registerMultiblock(GeneratorMultiblockTier2)
		registerMultiblock(GeneratorMultiblockTier3)

		registerMultiblock(CarbonPrinterMultiblock)
		registerMultiblock(CarbonPrinterMultiblockMirrored)
		registerMultiblock(TechnicalPrinterMultiblock)
		registerMultiblock(TechnicalPrinterMultiblockMirrored)
		registerMultiblock(GlassPrinterMultiblock)
		registerMultiblock(GlassPrinterMultiblockMirrored)
		registerMultiblock(ArmorPrinterMultiblock)
		registerMultiblock(ArmorPrinterMultiblockMirrored)

		registerMultiblock(CarbonProcessorMultiblock)

		registerMultiblock(StandardAmmoPressMultiblock)

		// Crafting
		registerMultiblock(CentrifugeMultiblock)
		registerMultiblock(CompressorMultiblock)
		registerMultiblock(FabricatorMultiblock)
		registerMultiblock(CircuitfabMultiblock)
		registerMultiblock(PlatePressMultiblock)
		registerMultiblock(GasFurnaceMultiblock)
		registerMultiblock(MissileLoaderMultiblock)
		registerMultiblock(AmmoLoaderMultiblock)
		registerMultiblock(AutoMasonMultiblock.AutoMasonRight)
		registerMultiblock(AutoMasonMultiblock.AutoMasonLeft)
		registerMultiblock(AutoMasonMultiblock.AutoMasonRightMergable)
		registerMultiblock(AutoMasonMultiblock.AutoMasonLeftMergable)
		registerMultiblock(FermenterMultiblock)
		registerMultiblock(DehydratorMultiblock)

		// Moreso powered multis than ship multis, could go in either spot tbh
		registerMultiblock(MiningLaserMultiblockTier1Top)
		registerMultiblock(MiningLaserMultiblockTier1TopMirrored)
		registerMultiblock(MiningLaserMultiblockTier1Bottom)
		registerMultiblock(MiningLaserMultiblockTier1BottomMirrored)
		registerMultiblock(MiningLaserMultiblockTier1Side)
		registerMultiblock(MiningLaserMultiblockTier1SideMirrored)
		registerMultiblock(MiningLaserMultiblockTier2Top)
		registerMultiblock(MiningLaserMultiblockTier2TopMirrored)
		registerMultiblock(MiningLaserMultiblockTier2Bottom)
		registerMultiblock(MiningLaserMultiblockTier2BottomMirrored)
		registerMultiblock(MiningLaserMultiblockTier2Side)
		registerMultiblock(MiningLaserMultiblockTier2SideMirrored)
		registerMultiblock(MiningLaserMultiblockTier3Top)
		registerMultiblock(MiningLaserMultiblockTier3TopMirrored)
		registerMultiblock(MiningLaserMultiblockTier3Bottom)
		registerMultiblock(MiningLaserMultiblockTier3BottomMirrored)
		registerMultiblock(MiningLaserMultiblockTier3Side)
		registerMultiblock(MiningLaserMultiblockTier3SideMirrored)
		registerMultiblock(MiningLaserMultiblockTier4Top)
		registerMultiblock(MiningLaserMultiblockTier4TopMirrored)
		registerMultiblock(MiningLaserMultiblockTier4Bottom)
		registerMultiblock(MiningLaserMultiblockTier4BottomMirrored)
		registerMultiblock(MiningLaserMultiblockTier4Side)
		registerMultiblock(MiningLaserMultiblockTier4SideMirrored)

		// Gas
		registerMultiblock(CanisterGasCollectorMultiblock, "GasCollectorMultiblock")
		registerMultiblock(CanisterGasCollectorMultiblock)
		registerMultiblock(CanisterVentMultiblock, "VentMultiblock")
		registerMultiblock(CanisterVentMultiblock)
		registerMultiblock(GasPowerPlantMultiblock)

		// Defenses
		registerMultiblock(AreaShield5)
		registerMultiblock(AreaShield10)
		registerMultiblock(AreaShield20)
		registerMultiblock(AreaShield30)
		registerMultiblock(AreaShield70)

		registerMultiblock(MobDefender)

		// Starship weapons
		registerMultiblock(LaserCannonStarshipWeaponMultiblock)
		registerMultiblock(EMPMissileStarshipWeaponMultiblock)
		registerMultiblock(PlasmaCannonStarshipWeaponMultiblock)
		registerMultiblock(PulseCannonStarshipWeaponMultiblock)
		registerMultiblock(InterceptorCannonStarshipWeaponMultiblock)
		registerMultiblock(HeavyLaserStarshipWeaponMultiblock)
		registerMultiblock(AIHeavyLaserStarshipWeaponMultiblock)
		registerMultiblock(AIPhaserStarshipWeaponMultiblock)
		registerMultiblock(TorpedoStarshipWeaponMultiblock)
		registerMultiblock(PointDefenseStarshipWeaponMultiblockTop)
		registerMultiblock(PointDefenseStarshipWeaponMultiblockSide)
		registerMultiblock(PointDefenseStarshipWeaponMultiblockBottom)
		registerMultiblock(ProbeStarshipWeaponMultiblock)
		registerMultiblock(ProbeStarshipWeaponMultiblockMirrored)
		registerMultiblock(VerticalProbeStarshipWeaponMultiblock)
		registerMultiblock(VerticalProbeStarshipWeaponMultiblockMirrored)
		registerMultiblock(AdvancedProbeStarshipWeaponMultiblock)
		registerMultiblock(AdvancedProbeStarshipWeaponMultiblockMirrored)
		registerMultiblock(VerticalAdvancedProbeStarshipWeaponMultiblock)
		registerMultiblock(VerticalAdvancedProbeStarshipWeaponMultiblockMirrored)
		registerMultiblock(TopLightTurretMultiblock)
		registerMultiblock(BottomLightTurretMultiblock)
		registerMultiblock(TopHeavyTurretMultiblock)
		registerMultiblock(BottomHeavyTurretMultiblock)
		registerMultiblock(TopAssaultTurretMultiblock)
		registerMultiblock(BottomAssaultTurretMultiblock)
		registerMultiblock(TopTriTurretMultiblock)
		registerMultiblock(BottomTriTurretMultiblock)
		registerMultiblock(TopIonTurretMultiblock)
		registerMultiblock(BottomIonTurretMultiblock)
		registerMultiblock(TopQuadTurretMultiblock)
		registerMultiblock(BottomQuadTurretMultiblock)
		registerMultiblock(TopACAPTurretMultiblock)
		registerMultiblock(BottomACAPTurretMultiblock)
		registerMultiblock(TopGaussCannonMultiblock)
		registerMultiblock(BottomGaussCannonMultiblock)
		registerMultiblock(HorizontalRocketStarshipWeaponMultiblock)
		registerMultiblock(CustomTurretBaseMultiblock.CustomTurretBaseMultiblockTop)
		registerMultiblock(CustomTurretBaseMultiblock.CustomTurretBaseMultiblockBottom)
		registerMultiblock(UpwardRocketStarshipWeaponMultiblock)
		registerMultiblock(DownwardRocketStarshipWeaponMultiblock)
		registerMultiblock(PhaserStarshipWeaponMultiblock)
		registerMultiblock(MiniPhaserStarshipWeaponMultiblock)
		registerMultiblock(HeavyLogisticsCannonMultiblock)
		registerMultiblock(LightLogisticsCannonMultiblock)
		registerMultiblock(WebifierStarshipWeaponMultiblock)
		registerMultiblock(TopLightMissileLauncherStarshipWeaponMultiblock)
		registerMultiblock(BottomLightMissileLauncherStarshipWeaponMultiblock)
		registerMultiblock(SkirmishCommandBurstMultiblock)
		registerMultiblock(ShieldCommandBurstMultiblock)
		registerMultiblock(CapitalShieldCommandBurstMultiblock)
		registerMultiblock(CapitalSkirmishCommandBurstMultiblock)

		registerMultiblock(TopThermonuclearMissileWeaponMultiblock)
		registerMultiblock(BottomThermonuclearMissileWeaponMultiblock)
		registerMultiblock(TopArsenalStarshipWeaponMultiblock)
		registerMultiblock(BottomArsenalStarshipWeaponMultiblock)
		registerMultiblock(HorizontalSwarmMissileStarshipWeaponMultiblock)
		//registerMultiblock(TopSwarmMissileStarshipWeaponMultiblock)
		//registerMultiblock(BottomSwarmMissileStarshipWeaponMultiblock)
		registerMultiblock(NeutralizerStarshipWeaponMultiblock)
		registerMultiblock(ScramblerStarshipWeaponMultiblock)
		registerMultiblock(ArtilleryStarshipWeaponMultiblock)
		registerMultiblock(DoomsdayDeviceWeaponMultiblock)

		// Starship event weapons
		registerMultiblock(SonicMissileWeaponMultiblock)
		registerMultiblock(PumpkinCannonStarshipWeaponMultiblock)
		registerMultiblock(CthulhuBeamStarshipWeaponMultiblockBottom)
		registerMultiblock(CthulhuBeamStarshipWeaponMultiblockTop)
		registerMultiblock(CthulhuBeamStarshipWeaponMultiblockSide)
		registerMultiblock(FlamethrowerStarshipWeaponMultiblock)
		registerMultiblock(CapitalBeamStarshipWeaponMultiblock)
		registerMultiblock(GazeStarshipWeaponMultiblock)
		registerMultiblock(SkullThrowerStarshipWeaponMultiblock)
		registerMultiblock(TopAutocannonMultiblock)
		registerMultiblock(BottomAutocannonMultiblock)
		registerMultiblock(HeavyNeutralizerStarshipWeaponMultiblock)
		registerMultiblock(TopRapidHeavyMissileLauncherMultiblock)
		registerMultiblock(BottomRapidHeavyMissileLauncherMultiblock)

		// Starship test weapons
		//registerMultiblock(TestBoidCannonStarshipWeaponMultiblock)

		// Starship utilities
		registerMultiblock(FauxReactorMultiblock)
		registerMultiblock(BattleCruiserReactorMultiblock)
		registerMultiblock(CruiserReactorMultiblock)
		registerMultiblock(BargeReactorMultiBlock)
		registerMultiblock(MiniReactorMultiblock)
		registerMultiblock(SmallReactorMultiblock)
		registerMultiblock(MediumReactorMultiblock)
		registerMultiblock(LargeReactorMultiblock)
		registerMultiblock(FuelTankMultiblock)
		registerMultiblock(IndustrialInvulnerabilityUnitMultiblock)
		registerMultiblock(FreighterCargoMultiblock)

		registerMultiblock(OdometerMultiblock)
		registerMultiblock(LandingGearMultiblock)
		registerMultiblock(MagazineMultiblock)
		registerMultiblock(MagazineMultiblockMirrored)

		registerMultiblock(NavigationComputerMultiblockBasic)
		registerMultiblock(VerticalNavigationComputerMultiblockAdvanced)
		registerMultiblock(HorizontalNavigationComputerMultiblockAdvanced)
		registerMultiblock(HorizontalNavigationComputerMultiblockAdvanced, "NavigationComputerMultiblockAdvanced")
		registerMultiblock(JumpFieldGeneratorMultiblock)
		registerMultiblock(JumpBeaconMultiblock)

		registerMultiblock(HyperdriveMultiblockClass1)
		registerMultiblock(HyperdriveMultiblockClass2)
		registerMultiblock(HyperdriveMultiblockClass3)
		registerMultiblock(HyperdriveMultiblockClass4)
		registerMultiblock(HyperHyperDrive)

		// Starship shields
		registerMultiblock(ShieldMultiblockClass08Right)
		registerMultiblock(ShieldMultiblockClass08Left)
		registerMultiblock(ShieldMultiblockClass20)
		registerMultiblock(ShieldMultiblockClass30)
		registerMultiblock(ShieldMultiblockClass65)
		registerMultiblock(ShieldMultiblockClass85)
		registerMultiblock(ShieldMultiblockClass08i)
		registerMultiblock(BoxShieldMultiblock)
		registerMultiblock(BubbleShieldMultiblock)
		registerMultiblock(EventShieldMultiblock)

		// Starship misc
		// registerMultiblock(StandardGravityWellMultiblock)
		// registerMultiblock(AmplifiedGravityWellMultiblock)
		registerMultiblock(HornMultiblock)
		registerMultiblock(InterdictionWellMultiblock)
		registerMultiblock(DisruptorMultiblock)

		// Machine
		registerMultiblock(ShipFactoryMultiblock)
		registerMultiblock(AdvancedShipFactoryMultiblock)
		registerMultiblock(AdvancedShipFactoryParent.AdvancedShipFactoryMergeableRight)
		registerMultiblock(AdvancedShipFactoryParent.AdvancedShipFactoryMergeableLeft)
		registerMultiblock(AdvancedShipFactoryParent.AdvancedShipFactoryMergeableDouble)

		registerMultiblock(DecomposerMultiblock)

		// Misc
		registerMultiblock(ItemSplitterMultiblock)
		registerMultiblock(DisconnectedDockingTubeMultiblock)
		registerMultiblock(ConnectedDockingTubeMultiblock)
		registerMultiblock(CryoPodMultiblock)
		registerMultiblock(AirlockMultiblock)
		registerMultiblock(ExpandableAirlock)
		registerMultiblock(TractorBeamMultiblock)
		registerMultiblock(MediumTractorBeamMultiblock)
		registerMultiblock(LargeTractorBeamMultiblock)

		registerMultiblock(BazaarTerminalMultiblock.BazaarTerminalMultiblockStandard)
		registerMultiblock(BazaarTerminalMultiblock.BazaarTerminalMultiblockMergeableRight)
		registerMultiblock(BazaarTerminalMultiblock.BazaarTerminalMultiblockMergeableLeft)

		//registerMultiblock(AntiAirCannonBaseMultiblock)
		//registerMultiblock(AntiAirCannonTurretMultiblock)

		/*
		if (ConfigurationFiles.featureFlags().graphTransfer) {
			registerMultiblock(ChemicalProcessorMultiblock)
			registerMultiblock(PumpMultiblock)
		}
		 */

		// Fluids
		registerMultiblock(BasicFluidStorageTankMultiblock)
		registerMultiblock(CanisterUnloaderMultiblock)
	}

	private fun sortMultiblocks() {
		for (multi in getAllMultiblocks()) {
			byDetectionName[multi.name].add(multi)

			if (multi.alternativeDetectionNames.isEmpty()) continue

			for (altName in multi.alternativeDetectionNames) {
				byDetectionName[altName].add(multi)
			}
		}
	}

	private fun registerMultiblock(multiblock: Multiblock) {
		val name = multiblock.javaClass.simpleName ?: throw IllegalArgumentException("Provided anonymous multiblock class!")

		if (multiblocks.containsKey(name)) {
			throw IllegalArgumentException("Attempted to register duplicate multiblock name! Exisitng: ${multiblocks[name]}, new: $multiblock")
		}

		multiblocks[name] = multiblock
	}

	/**
	 * Registers a multiblock under a different storage identifier. This is to be used in the case a class has to be renamed, or similar.
	 **/
	private fun registerMultiblock(multiblock: Multiblock, storageAlias: String) {
		if (multiblocks.containsKey(storageAlias)) {
			throw IllegalArgumentException("Attempted to register duplicate multiblock name! Exisitng: ${multiblocks[storageAlias]}, new: $multiblock")
		}

		multiblocks[storageAlias] = multiblock
	}

	fun getAllMultiblocks() = multiblocks.values

	fun getByDetectionName(name: String): List<Multiblock> {
		return byDetectionName[name].toList()
	}

	fun getByStorageName(name: String): Multiblock? {
		return multiblocks[name]
	}
}
