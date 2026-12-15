package net.horizonsend.ion.server.features.ai.starship

import net.horizonsend.ion.common.utils.text.colors.ABYSSAL_DESATURATED_RED
import net.horizonsend.ion.common.utils.text.colors.HEColorScheme
import net.horizonsend.ion.common.utils.text.colors.PIRATE_SATURATED_RED
import net.horizonsend.ion.common.utils.text.colors.PRIVATEER_LIGHT_TEAL
import net.horizonsend.ion.common.utils.text.colors.PRIVATEER_MEDIUM_TEAL
import net.horizonsend.ion.common.utils.text.colors.WATCHER_STANDARD
import net.horizonsend.ion.common.utils.text.colors.吃饭人_STANDARD
import net.horizonsend.ion.server.configuration.util.IntegerAmount
import net.horizonsend.ion.server.configuration.util.StaticIntegerAmount
import net.horizonsend.ion.server.configuration.util.VariableIntegerAmount
import net.horizonsend.ion.server.core.registration.keys.CustomItemKeys
import net.horizonsend.ion.server.features.ai.AIControllerFactories
import net.horizonsend.ion.server.features.ai.AIControllerFactory
import net.horizonsend.ion.server.features.ai.configuration.AITemplate
import net.horizonsend.ion.server.features.ai.configuration.AITemplate.CreditRewardProviderConfiguration
import net.horizonsend.ion.server.features.ai.configuration.AITemplate.ItemRewardProviderConfiguration
import net.horizonsend.ion.server.features.ai.configuration.AITemplate.SLXPRewardProviderConfiguration
import net.horizonsend.ion.server.features.ai.faction.AIFaction
import net.horizonsend.ion.server.features.ai.faction.AIFaction.Companion.ABYSSAL
import net.horizonsend.ion.server.features.ai.faction.AIFaction.Companion.PIRATES
import net.horizonsend.ion.server.features.ai.faction.AIFaction.Companion.PUMPKINS
import net.horizonsend.ion.server.features.ai.faction.AIFaction.Companion.SKELETONS
import net.horizonsend.ion.server.features.ai.faction.AIFaction.Companion.SYSTEM_DEFENSE_FORCES
import net.horizonsend.ion.server.features.ai.faction.AIFaction.Companion.TSAII_RAIDERS
import net.horizonsend.ion.server.features.ai.faction.AIFaction.Companion.WATCHERS
import net.horizonsend.ion.server.features.ai.faction.AIFaction.Companion.miningGuildMini
import net.horizonsend.ion.server.features.ai.faction.AIFaction.Companion.吃饭人
import net.horizonsend.ion.server.features.ai.spawning.formatLocationSupplier
import net.horizonsend.ion.server.features.ai.spawning.ships.SpawnedShip
import net.horizonsend.ion.server.features.ai.spawning.spawner.mechanics.BagSpawner
import net.horizonsend.ion.server.features.ai.spawning.spawner.mechanics.BagSpawner.Companion.asBagSpawned
import net.horizonsend.ion.server.features.starship.StarshipType
import net.horizonsend.ion.server.features.world.WorldSettings.DroppedItem
import net.kyori.adventure.text.Component.text
import org.bukkit.Material
import java.util.function.Supplier

/**
 * Fully realized, spawnable, AI templates
 *
 * These rely on a starship template (defined elsewhere), behavior information, and module information
 *
 * These are applied to the starship once it is spawned using info from the starship template
 **/
object AITemplateRegistry {
	private val templates = mutableMapOf<String, AITemplate>()

	fun all(): Map<String, AITemplate> = templates

	// START_TEST_FACTION
	val TEST_JAMMER = registerTemplate(
		builder(
			identifier = "TEST_JAMMER",
			template = StarshipTemplateRegistry.TEST_JAMMER,
			controllerFactory = AIControllerFactories.jammingGunship,
			engagementRange = 2500.0
		).build()
	)

	val TEST_LOGISTIC = registerTemplate(
		builder(
			identifier = "TEST_LOGISTIC",
			template = StarshipTemplateRegistry.TEST_LOGISTIC,
			controllerFactory = AIControllerFactories.logisticCorvette,
			engagementRange = 2500.0
		).build()
	)

	val TEST_BATTLECRUISER = registerTemplate(
		builder(
			identifier = "TEST_BATTLECRUISER",
			template = StarshipTemplateRegistry.TEST_BATTLECRUISER,
			controllerFactory = AIControllerFactories.battlecruiser,
			engagementRange = 5000.0
		).build()
	)

	val TEST_DISINTEGRATOR = registerTemplate(
		builder(
			identifier = "TEST_DISINTEGRATOR",
			template = StarshipTemplateRegistry.TEST_DISINTEGRATOR,
			controllerFactory = AIControllerFactories.advancedDestroyer,
			engagementRange = 5000.0
		).build()
	)

	val TEST_CYCLE = registerTemplate(
		builder(
			identifier = "TEST_CYCLE",
			template = StarshipTemplateRegistry.TEST_CYCLE,
			controllerFactory = AIControllerFactories.advancedFrigate,
			engagementRange = 2500.0
		).build()
	)
	// END_TEST_FACTION

	// START_WATCHER
	val VERDOLITH_REINFORCEMENT = registerTemplate(
		builder(
			identifier = "VERDOLITH_REINFORCEMENT",
			template = StarshipTemplateRegistry.VERDOLITH,
			controllerFactory = AIControllerFactories.frigate,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(WATCHERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(10000.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.0f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(250.0))
			.build()
	)

	val VERDOLITH_REINFORCED = registerTemplate(
		builder(
			identifier = "VERDOLITH_REINFORCED",
			template = StarshipTemplateRegistry.VERDOLITH,
			controllerFactory = AIControllerFactories.frigate,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(WATCHERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(10000.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.0f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(250.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.85,
					delay = 100L,
					broadcastMessage = "<italic><$WATCHER_STANDARD>You cannot decipher the transmission from the incoming alien ship",
					reinforcementShips = listOf(spawnChance(WATCHERS.asSpawnedShip(VERDOLITH_REINFORCEMENT), 1.0))
				)
			)
			.build()
	)

	val TERALITH = registerTemplate(
		builder(
			identifier = "TERALITH",
			template = StarshipTemplateRegistry.TERALITH,
			controllerFactory = AIControllerFactories.frigate,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(WATCHERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(15600.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.0f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(250.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.75,
					delay = 100L,
					broadcastMessage = "<italic><$WATCHER_STANDARD>You cannot decipher the transmission from the incoming alien ship",
					reinforcementShips = listOf(spawnChance(WATCHERS.asSpawnedShip(VERDOLITH_REINFORCEMENT), 1.0))
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.25,
					delay = 100L,
					broadcastMessage = "<italic><$WATCHER_STANDARD>You cannot decipher the transmission from the incoming alien ship",
					reinforcementShips = listOf(spawnChance(WATCHERS.asSpawnedShip(VERDOLITH_REINFORCEMENT), 1.0))
				)
			)
			.build()
	)

	val ARBOREALITH = registerTemplate(
		builder(
			identifier = "ARBOREALITH",
			template = StarshipTemplateRegistry.ARBOREALITH,
			controllerFactory = AIControllerFactories.destroyer,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(WATCHERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(18000.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.0f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(250.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.75,
					delay = 100L,
					broadcastMessage = "<italic><$WATCHER_STANDARD>You cannot decipher the transmission from the incoming alien ship",
					reinforcementShips = listOf(spawnChance(WATCHERS.asSpawnedShip(VERDOLITH_REINFORCEMENT), 1.0))
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.25,
					delay = 100L,
					broadcastMessage = "<italic><$WATCHER_STANDARD>You cannot decipher the transmission from the incoming alien ship",
					reinforcementShips = listOf(spawnChance(WATCHERS.asSpawnedShip(VERDOLITH_REINFORCEMENT), 1.0))
				)
			)
			.build()
	)

	// END_WATCHER
	// START_吃饭人
	val MALINGSHU_REINFORCEMENT = registerTemplate(
		builder(
			identifier = "MALINGSHU_REINFORCEMENT",
			template = StarshipTemplateRegistry.MALINGSHU,
			controllerFactory = AIControllerFactories.miniFrigate,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(吃饭人)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(9000.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.0f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(250.0))
			.build()
	)

	val MIANBAO_REINFORCEMENT = registerTemplate(
		builder(
			identifier = "MIANBAO_REINFORCEMENT",
			template = StarshipTemplateRegistry.MIANBAO,
			controllerFactory = AIControllerFactories.frigate,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(吃饭人)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(7800.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.0f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(500.0))
			.build()
	)

	val MIANBAOZHA = registerTemplate(
		builder(
			identifier = "MIANBAOZHA",
			template = StarshipTemplateRegistry.MIANBAOZHA,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(吃饭人)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(750.0))
			.build()
	)

	val LOUMAI = registerTemplate(
		builder(
			identifier = "LOUMAI",
			template = StarshipTemplateRegistry.LOUMAI,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(吃饭人)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(6000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(500.0))
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.60,
					delay = 100L,
					broadcastMessage = "<italic><$吃饭人_STANDARD>You detect a cacophony of transmissions",
				) {
					val locationSupplier = Supplier {it.getCenter().toLocation(it.starship.world)}
					BagSpawner.asReinforcement(
						formatLocationSupplier(locationSupplier, 200.0, 300.0),
						BagSpawner.withFleetScaling(
							VariableIntegerAmount(4, 6),
							locationSupplier,
							shipWeight = 0.3,
							threshold = 4),
						null,
						null,
						asBagSpawned(吃饭人.asSpawnedShip(MIANBAOZHA).withRandomRadialOffset(55.0, 100.0, 0.0), 2),
					)(it)
				})
			.build()
	)

	val MALINGSHU_REINFORCED = registerTemplate(
		builder(
			identifier = "MALINGSHU_REINFORCED",
			template = StarshipTemplateRegistry.MALINGSHU,
			controllerFactory = AIControllerFactories.miniFrigate,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(吃饭人)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(9000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(250.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.85,
					delay = 100L,
					broadcastMessage = "<italic><$吃饭人_STANDARD>You cannot decipher the transmission from the incoming alien ship",
					reinforcementShips = listOf(spawnChance(吃饭人.asSpawnedShip(MIANBAO_REINFORCEMENT), 1.0))
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.25,
					delay = 100L,
					broadcastMessage = "<italic><$吃饭人_STANDARD>You cannot decipher the transmission from the incoming alien ship",
					reinforcementShips = listOf(spawnChance(吃饭人.asSpawnedShip(MIANBAOZHA), 1.0))
				)
			)
			.build()
	)

	val MIANBAO_REINFORCED = registerTemplate(
		builder(
			identifier = "MIANBAO_REINFORCED",
			template = StarshipTemplateRegistry.MIANBAO,
			controllerFactory = AIControllerFactories.miniFrigate,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(吃饭人)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(7800.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(500.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.85,
					delay = 100L,
					broadcastMessage = "<italic><$吃饭人_STANDARD>You cannot decipher the transmission from the incoming alien ship",
					reinforcementShips = listOf(spawnChance(吃饭人.asSpawnedShip(MALINGSHU_REINFORCEMENT), 1.0))
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.25,
					delay = 100L,
					broadcastMessage = "<italic><$吃饭人_STANDARD>You cannot decipher the transmission from the incoming alien ship",
					reinforcementShips = listOf(spawnChance(吃饭人.asSpawnedShip(MIANBAOZHA), 1.0))
				)
			)
			.build()
	)

	val FASHIGUN = registerTemplate(
		builder(
			identifier = "FASHIGUN",
			template = StarshipTemplateRegistry.FASHIGUN,
			controllerFactory = AIControllerFactories.destroyer,
			engagementRange = 2500.0
		)
			.addFactionConfiguration(吃饭人)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.9))
			.addRewardProvider(CreditRewardProviderConfiguration(20000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(500.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.0f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(
				AITemplate.ItemBagRewardProviderConfiguration(
					maxBagSize = 1.0,
					minBagModifier = 0.5,
					items = listOf(
						DroppedItem(
							itemString = CustomItemKeys.CIRCUIT_BOARD.key,
							dropChance = 0.9f,
							amount = StaticIntegerAmount(1)
						)
					)
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.70,
					delay = 100L,
					broadcastMessage = "<italic><$吃饭人_STANDARD>You detect a cacophony of transmissions",
				) {
					val locationSupplier = Supplier {it.getCenter().toLocation(it.starship.world)}
					BagSpawner.asReinforcement(
						formatLocationSupplier(locationSupplier, 200.0, 300.0),
						BagSpawner.withFleetScaling(
							VariableIntegerAmount(5, 8),
							locationSupplier,
							shipWeight = 0.4,
							threshold = 5),
						null,
						null,
						asBagSpawned(吃饭人.asSpawnedShip(MIANBAOZHA).withRandomRadialOffset(55.0, 100.0, 0.0), 2),
					)(it)
				})
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.55,
					delay = 100L,
					broadcastMessage = "<italic><$吃饭人_STANDARD>You detect a cacophony of transmissions",
				) {
					val locationSupplier = Supplier {it.getCenter().toLocation(it.starship.world)}
					BagSpawner.asReinforcement(
						formatLocationSupplier(locationSupplier, 200.0, 300.0),
						BagSpawner.withFleetScaling(
							VariableIntegerAmount(5, 8),
							locationSupplier,
							shipWeight = 0.4,
							threshold = 5),
						null,
						null,
						asBagSpawned(吃饭人.asSpawnedShip(MIANBAOZHA).withRandomRadialOffset(55.0, 100.0, 0.0), 2),
					)(it)
				})
			.build()
	)
	// END_吃饭人
	// START_PIRATE

	val ISKAT = registerTemplate(
		builder(
			identifier = "ISKAT",
			template = StarshipTemplateRegistry.ISKAT,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.4))
			.addRewardProvider(CreditRewardProviderConfiguration(1500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val VOSS = registerTemplate(
		builder(
			identifier = "VOSS",
			template = StarshipTemplateRegistry.VOSS,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.4))
			.addRewardProvider(CreditRewardProviderConfiguration(1500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val HECTOR = registerTemplate(
		builder(
			identifier = "HECTOR",
			template = StarshipTemplateRegistry.HECTOR,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.4))
			.addRewardProvider(CreditRewardProviderConfiguration(1500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val HIRO = registerTemplate(
		builder(
			identifier = "HIRO",
			template = StarshipTemplateRegistry.HIRO,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.4))
			.addRewardProvider(CreditRewardProviderConfiguration(1500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val WASP = registerTemplate(
		builder(
			identifier = "WASP",
			template = StarshipTemplateRegistry.WASP,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.4))
			.addRewardProvider(CreditRewardProviderConfiguration(1500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val FRENZ = registerTemplate(
		builder(
			identifier = "FRENZ",
			template = StarshipTemplateRegistry.FRENZ,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.4))
			.addRewardProvider(CreditRewardProviderConfiguration(1500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val TEMPEST = registerTemplate(
		builder(
			identifier = "TEMPEST",
			template = StarshipTemplateRegistry.TEMPEST,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.4))
			.addRewardProvider(CreditRewardProviderConfiguration(1500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val VELASCO = registerTemplate(
		builder(
			identifier = "VELASCO",
			template = StarshipTemplateRegistry.VELASCO,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.4))
			.addRewardProvider(CreditRewardProviderConfiguration(1500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val ANAAN = registerTemplate(
		builder(
			identifier = "ANAAN",
			template = StarshipTemplateRegistry.ANAAN,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.5))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val VENDETTA = registerTemplate(
		builder(
			identifier = "VENDETTA",
			template = StarshipTemplateRegistry.VENDETTA,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.5))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val CORMORANT = registerTemplate(
		builder(
			identifier = "CORMORANT",
			template = StarshipTemplateRegistry.CORMORANT,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.5))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val MANTIS = registerTemplate(
		builder(
			identifier = "MANTIS",
			template = StarshipTemplateRegistry.MANTIS,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.5))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val HERNSTEIN = registerTemplate(
		builder(
			identifier = "HERNSTEIN",
			template = StarshipTemplateRegistry.HERNSTEIN,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.5))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val FYR = registerTemplate(
		builder(
			identifier = "FYR",
			template = StarshipTemplateRegistry.FYR,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.5))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.build()
	)

	val BLOODSTAR = registerTemplate(
		builder(
			identifier = "BLOODSTAR",
			template = StarshipTemplateRegistry.BLOODSTAR,
			controllerFactory = AIControllerFactories.corvette,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.8))
			.addRewardProvider(CreditRewardProviderConfiguration(5000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2000.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.85,
					delay = 100L,
					broadcastMessage = "<italic><red>Did you really think we would risk this ship without an escort fleet? We'll enjoy looting your corpse!",
					reinforcementShips = listOf(
						spawnChance(PIRATES.asSpawnedShip(CORMORANT), 1.0)
					)
				)
			)
			.build()
	)
	// START_PIRATE_T2
	val RANKOR_II = registerTemplate(
		builder(
			identifier = "RANKOR_II",
			template = StarshipTemplateRegistry.RANKOR_II,
			controllerFactory = AIControllerFactories.heavystarfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.65))
			.addRewardProvider(CreditRewardProviderConfiguration(4000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.build()
	)
	val MANKAR_II = registerTemplate(
		builder(
			identifier = "MANKAR_II",
			template = StarshipTemplateRegistry.MANKAR_II,
			controllerFactory = AIControllerFactories.scrambler,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.65))
			.addRewardProvider(CreditRewardProviderConfiguration(4000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.build()
	)
	val GROZA_II = registerTemplate(
		builder(
			identifier = "GROZA_II",
			template = StarshipTemplateRegistry.GROZA_II,
			controllerFactory = AIControllerFactories.scrambler,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.65))
			.addRewardProvider(CreditRewardProviderConfiguration(4000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.build()
	)
	val HIRO_II = registerTemplate(
		builder(
			identifier = "RANKOR_II",
			template = StarshipTemplateRegistry.HIRO_II,
			controllerFactory = AIControllerFactories.lightstarfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.65))
			.addRewardProvider(CreditRewardProviderConfiguration(4000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.build()
	)
	val TEMPEST_II = registerTemplate(
		builder(
			identifier = "TEMPEST_II",
			template = StarshipTemplateRegistry.TEMPEST_II,
			controllerFactory = AIControllerFactories.heavystarfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.65))
			.addRewardProvider(CreditRewardProviderConfiguration(4000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.build()
	)
	val VELASCO_II = registerTemplate(
		builder(
			identifier = "MANTIS_II",
			template = StarshipTemplateRegistry.VELASCO_II,
			controllerFactory = AIControllerFactories.heavystarfighter,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.65))
			.addRewardProvider(CreditRewardProviderConfiguration(4000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.build()
	)
	val MANTIS_II= registerTemplate(
		builder(
			identifier = "MANTIS_II",
			template = StarshipTemplateRegistry.MANTIS_II,
			controllerFactory = AIControllerFactories.assaultgunship,
			engagementRange = 750.0
		)
			.addFactionConfiguration(PIRATES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.70))
			.addRewardProvider(CreditRewardProviderConfiguration(5500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3500.0))
			.build()
	)

	// END_PIRATE_T2
	// END_PIRATE
	// START_PRIVATEER

	val BULWARK = registerTemplate(
		builder(
			identifier = "BULWARK",
			template = StarshipTemplateRegistry.BULWARK,
			controllerFactory = AIControllerFactories.corvette,
			engagementRange = 1250.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.8))
			.addRewardProvider(CreditRewardProviderConfiguration(7000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)

	val RESOLUTE = registerTemplate(
		builder(
			identifier = "RESOLUTE",
			template = StarshipTemplateRegistry.RESOLUTE,
			controllerFactory = AIControllerFactories.destroyer,
			engagementRange = 1250.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(1.0))
			.addRewardProvider(CreditRewardProviderConfiguration(20000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3500.0))
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.70,
					delay = 100L,
					broadcastMessage = "<$PRIVATEER_LIGHT_TEAL>privateer</$PRIVATEER_LIGHT_TEAL> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
				) {
					val locationSupplier = Supplier {it.getCenter().toLocation(it.starship.world)}
					BagSpawner.asReinforcement(
						formatLocationSupplier(locationSupplier, 200.0, 300.0),
						BagSpawner.withFleetScaling(
							VariableIntegerAmount(5, 8),
							locationSupplier,
							shipWeight = 0.4,
							threshold = 5,
							superCapitalWeight = 2.0),
						null,
						null,
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(DAGGER).withRandomRadialOffset(100.0, 200.0, 0.0), 2),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(TENETA).withRandomRadialOffset(100.0, 200.0, 0.0), 2),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(CONTRACTOR).withRandomRadialOffset(75.0, 100.0, 0.0), 3),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK).withRandomRadialOffset(0.0, 75.0, 0.0), 9),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK).withRandomRadialOffset(0.0, 75.0, 0.0), 10),
					)(it)
				})
			.build()
	)

	val CONTRACTOR = registerTemplate(
		builder(
			identifier = "CONTRACTOR",
			template = StarshipTemplateRegistry.CONTRACTOR,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 1250.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.8))
			.addRewardProvider(CreditRewardProviderConfiguration(4500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)

	val DAGGER = registerTemplate(
		builder(
			identifier = "DAGGER",
			template = StarshipTemplateRegistry.DAGGER,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 1250.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.8))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)

	val DAYBREAK = registerTemplate(
		builder(
			identifier = "DAYBREAK",
			template = StarshipTemplateRegistry.DAYBREAK,
			controllerFactory = AIControllerFactories.corvette,
			engagementRange = 1250.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.8))
			.addRewardProvider(CreditRewardProviderConfiguration(5000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)

	val PATROLLER = registerTemplate(
		builder(
			identifier = "PATROLLER",
			template = StarshipTemplateRegistry.PATROLLER,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 650.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.8))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)

	val PROTECTOR = registerTemplate(
		builder(
			identifier = "PROTECTOR",
			template = StarshipTemplateRegistry.PROTECTOR,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 650.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.8))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)

	val VETERAN = registerTemplate(
		builder(
			identifier = "VETERAN",
			template = StarshipTemplateRegistry.VETERAN,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 650.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.8))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)

	val TENETA = registerTemplate(
		builder(
			identifier = "TENETA",
			template = StarshipTemplateRegistry.TENETA,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 650.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)

	val FURIOUS = registerTemplate(
		builder(
			identifier = "FURIOUS",
			template = StarshipTemplateRegistry.FURIOUS,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 650.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(2000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)

	val INFLICT = registerTemplate(
		builder(
			identifier = "INFLICT",
			template = StarshipTemplateRegistry.INFLICT,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 650.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(2000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)

	val PIONEER = registerTemplate(
		builder(
			identifier = "PIONEER",
			template = StarshipTemplateRegistry.PIONEER,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 650.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(2000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(3000.0))
			.build()
	)
	// START_PRIVATEER_T2
	val GRYPHON_II = registerTemplate(
		builder(
			identifier = "GRYPHON_II",
			template = StarshipTemplateRegistry.GRYPHON_II,
			controllerFactory = AIControllerFactories.scrambler,
			engagementRange = 750.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.8))
			.addRewardProvider(CreditRewardProviderConfiguration(3500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(4000.0))
			.build()
	)
	val STILETTO_II = registerTemplate(
		builder(
			identifier = "STILETTO_II",
			template = StarshipTemplateRegistry.STILETTO_II,
			controllerFactory = AIControllerFactories.assaultgunship,
			engagementRange = 750.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.85))
			.addRewardProvider(CreditRewardProviderConfiguration(3750.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(4000.0))
			.build()
	)
	val TENETA_II = registerTemplate(
		builder(
			identifier = "TENETA_II",
			template = StarshipTemplateRegistry.TENETA_II,
			controllerFactory = AIControllerFactories.heavystarfighter,
			engagementRange = 750.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.85))
			.addRewardProvider(CreditRewardProviderConfiguration(3750.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(4000.0))
			.build()
	)
	val VETERAN_II = registerTemplate(
		builder(
			identifier = "VETERAN_II",
			template = StarshipTemplateRegistry.VETERAN_II,
			controllerFactory = AIControllerFactories.assaultgunship,
			engagementRange = 750.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.85))
			.addRewardProvider(CreditRewardProviderConfiguration(3750.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(4000.0))
			.build()
	)
	val HOSPITALLER = registerTemplate(
		builder(
			identifier = "HOSPITALLER",
			template = StarshipTemplateRegistry.HOSPITALLER,
			controllerFactory = AIControllerFactories.frigate,
			engagementRange = 750.0,
		)
			.addFactionConfiguration(SYSTEM_DEFENSE_FORCES)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.90))
			.addRewardProvider(CreditRewardProviderConfiguration(5500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(4500.0))
			.build()
	)
	// END_PRIVATEER_T2
	// END_PRIVATEER
	// START_EXPLORER

	val WAYFINDER = registerTemplate(
		builder(
			identifier = "WAYFINDER",
			template = StarshipTemplateRegistry.WAYFINDER,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(400.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	val SPARROW = registerTemplate(
		builder(
			identifier = "SPARROW",
			template = StarshipTemplateRegistry.SPARROW,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(250.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	val NIMBLE = registerTemplate(
		builder(
			identifier = "NIMBLE",
			template = StarshipTemplateRegistry.NIMBLE,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(250.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	val DESSLE = registerTemplate(
		builder(
			identifier = "DESSLE",
			template = StarshipTemplateRegistry.DESSLE,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(550.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	val MINHAUL_CHETHERITE = registerTemplate(
		builder(
			identifier = "MINHAUL_CHETHERITE",
			template = StarshipTemplateRegistry.MINHAUL_CHETHERITE,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(250.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	val MINHAUL_REDSTONE = registerTemplate(
		builder(
			identifier = "MINHAUL_CHETHERITE",
			template = StarshipTemplateRegistry.MINHAUL_REDSTONE,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(250.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	val MINHAUL_TITANIUM = registerTemplate(
		builder(
			identifier = "MINHAUL_TITANIUM",
			template = StarshipTemplateRegistry.MINHAUL_TITANIUM,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(250.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	val EXOTRAN_TITANIUM = registerTemplate(
		builder(
			identifier = "EXOTRAN_TITANIUM",
			template = StarshipTemplateRegistry.EXOTRAN_TITANIUM,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(550.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	val EXOTRAN_CHETHERITE = registerTemplate(
		builder(
			identifier = "EXOTRAN_CHETHERITE",
			template = StarshipTemplateRegistry.EXOTRAN_CHETHERITE,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(550.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	val EXOTRAN_REDSTONE = registerTemplate(
		builder(
			identifier = "EXOTRAN_REDSTONE",
			template = StarshipTemplateRegistry.EXOTRAN_REDSTONE,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(550.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	val AMPH = registerTemplate(
		builder(
			identifier = "AMPH",
			template = StarshipTemplateRegistry.AMPH,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(400.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1000.0))
			.build()
	)

	// END_EXPLORER
	// START_MINING_GUILD

	val ANGLE = registerTemplate(
		builder(
			identifier = "ANGLE",
			template = StarshipTemplateRegistry.ANGLE,
			controllerFactory = AIControllerFactories.battlecruiser,
			engagementRange = 500.0
		)
			.addFactionConfiguration(AIFaction.MINING_GUILD)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(50000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1500.0))
			.addRewardProvider(
				AITemplate.ItemBagRewardProviderConfiguration(
					maxBagSize = 2.1,
					minBagModifier = 0.5,
					items = listOf(
						DroppedItem(
							itemString = CustomItemKeys.REACTIVE_ASSEMBLY.key,
							dropChance = 1.8f,
							amount = StaticIntegerAmount(1)
						),
						DroppedItem(
							itemString = CustomItemKeys.REACTIVE_MEMBRANE.key,
							dropChance = 1.5f,
							amount = StaticIntegerAmount(1)
						),
						DroppedItem(
							itemString = CustomItemKeys.REACTIVE_CHASSIS.key,
							dropChance = 1.0f,
							amount = StaticIntegerAmount(1)
						),
					)
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.90,
					delay = 150L,
					broadcastMessage = null, // hidden extra backup for large fleets
				) {
					val locationSupplier = Supplier {it.getCenter().toLocation(it.starship.world)}
					BagSpawner.asReinforcement(
						formatLocationSupplier(locationSupplier, 200.0, 300.0),
						BagSpawner.withFleetScaling(
							StaticIntegerAmount(0),
							locationSupplier,
							shipWeight = 0.4,
							threshold = 20),
						text("Backup responding in {3} at {0}, {2}", PRIVATEER_MEDIUM_TEAL),
						null,
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK).withRandomRadialOffset(200.0, 300.0, 0.0), 7),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(RESOLUTE).withRandomRadialOffset(100.0, 200.0, 0.0), 10),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(RESOLUTE).withRandomRadialOffset(50.0, 100.0, 0.0), 10),
					)(it)
				})
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.75,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(RESOLUTE), 1.0))
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.75,
					delay = 150L,
					broadcastMessage = null, // hidden extra backup for large fleets
				) {
					val locationSupplier = Supplier {it.getCenter().toLocation(it.starship.world)}
					BagSpawner.asReinforcement(
						formatLocationSupplier(locationSupplier, 200.0, 300.0),
						BagSpawner.withFleetScaling(
							StaticIntegerAmount(0),
							locationSupplier,
							shipWeight = 0.3,
							threshold = 15),
						null,
						null,
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK).withRandomRadialOffset(200.0, 300.0, 0.0), 7),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(RESOLUTE).withRandomRadialOffset(100.0, 200.0, 0.0), 10),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(RESOLUTE).withRandomRadialOffset(50.0, 100.0, 0.0), 10),
					)(it)
				})
			.build()
	)


	val DUNKLEOSTEUS = registerTemplate(
		builder(
			identifier = "DUNKLEOSTEUS",
			template = StarshipTemplateRegistry.DUNKLEOSTEUS,
			controllerFactory = AIControllerFactories.destroyer,
			engagementRange = 500.0
		)
			.addFactionConfiguration(AIFaction.MINING_GUILD)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(16000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1500.0))
			.addRewardProvider(
				AITemplate.ItemBagRewardProviderConfiguration(
					maxBagSize = 2.0,
					minBagModifier = 0.7,
					items = listOf(
						DroppedItem(
							itemString = CustomItemKeys.REACTIVE_CHASSIS.key,
							dropChance = 1.5f,
							amount = StaticIntegerAmount(1)
						),
					)
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.9,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(CONTRACTOR), 1.0))
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.75,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK), 1.0))
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.75,
					delay = 150L,
					broadcastMessage = null, //hidden extra backup
				) {
					val locationSupplier = Supplier {it.getCenter().toLocation(it.starship.world)}
					BagSpawner.asReinforcement(
						formatLocationSupplier(locationSupplier, 200.0, 300.0),
						BagSpawner.withFleetScaling(
							StaticIntegerAmount(0),
							locationSupplier,
							shipWeight = 0.4,
							threshold = 8),
						null,
						null,
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(DAGGER).withRandomRadialOffset(100.0, 200.0, 0.0), 2),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(CONTRACTOR).withRandomRadialOffset(75.0, 100.0, 0.0), 3),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK).withRandomRadialOffset(25.0, 50.0, 0.0), 5),
					)(it)
				})
			.build()
	)

	val GROUPER = registerTemplate(
		builder(
			identifier = "GROUPER",
			template = StarshipTemplateRegistry.GROUPER,
			controllerFactory = AIControllerFactories.frigate,
			engagementRange = 500.0
		)
			.addFactionConfiguration(AIFaction.MINING_GUILD)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(6000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1500.0))
			.addRewardProvider(
				AITemplate.ItemBagRewardProviderConfiguration(
					maxBagSize = 2.0,
					minBagModifier = 0.7,
					items = listOf(
						DroppedItem(
							itemString = CustomItemKeys.ENRICHED_URANIUM.key,
							dropChance = 0.2f,
							amount = StaticIntegerAmount(1)
						),
					)
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.75,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK), 1.0))
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.75,
					delay = 150L,
					broadcastMessage = null, //hidden extra backup
				) {
					val locationSupplier = Supplier {it.getCenter().toLocation(it.starship.world)}
					BagSpawner.asReinforcement(
						formatLocationSupplier(locationSupplier, 200.0, 300.0),
						BagSpawner.withFleetScaling(
							StaticIntegerAmount(0),
							locationSupplier,
							shipWeight = 0.3,
							threshold = 8),
						null,
						null,
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(DAGGER).withRandomRadialOffset(100.0, 200.0, 0.0), 2),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(CONTRACTOR).withRandomRadialOffset(75.0, 100.0, 0.0), 3),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK).withRandomRadialOffset(25.0, 50.0, 0.0), 5),
					)(it)
				})
			.build()
	)

	val OSTRICH = registerTemplate(
		builder(
			identifier = "OSTRICH",
			template = StarshipTemplateRegistry.OSTRICH,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 500.0
		)
			.addFactionConfiguration(AIFaction.MINING_GUILD)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(4000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1500.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.75,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK), 1.0))
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.75,
					delay = 150L,
					broadcastMessage = null, //hidden extra backup
				) {
					val locationSupplier = Supplier {it.getCenter().toLocation(it.starship.world)}
					BagSpawner.asReinforcement(
						formatLocationSupplier(locationSupplier, 200.0, 300.0),
						BagSpawner.withFleetScaling(
							StaticIntegerAmount(0),
							locationSupplier,
							shipWeight = 0.20,
							threshold = 6),
						null,
						null,
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(DAGGER).withRandomRadialOffset(100.0, 200.0, 0.0), 2),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(CONTRACTOR).withRandomRadialOffset(75.0, 100.0, 0.0), 3),
						asBagSpawned(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK).withRandomRadialOffset(25.0, 50.0, 0.0), 5),
					)(it)
				})
			.build()
	)

	val WOODPECKER = registerTemplate(
		builder(
			identifier = "WOODPECKER",
			template = StarshipTemplateRegistry.WOODPECKER,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 500.0
		)
			.addFactionConfiguration(AIFaction.MINING_GUILD)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(1000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1500.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.65,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(DAGGER), 1.0))
				)
			)
			.build()
	)

	val BEAVER = registerTemplate(
		builder(
			identifier = "BEAVER",
			template = StarshipTemplateRegistry.BEAVER,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 500.0
		)
			.addFactionConfiguration(AIFaction.MINING_GUILD)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(3000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1500.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.5,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(DAGGER), 1.0))
				)
			)
			.build()
	)

	val BADGER = registerTemplate(
		builder(
			identifier = "BADGER",
			template = StarshipTemplateRegistry.BADGER,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 500.0
		)
			.addFactionConfiguration(AIFaction.MINING_GUILD)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(2560.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1500.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.75,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(BULWARK), 1.0))
				)
			)
			.build()
	)

	val TYPE_V11 = registerTemplate(
		builder(
			identifier = "TYPE_V11",
			template = StarshipTemplateRegistry.TYPE_V11,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 500.0
		)
			.addFactionConfiguration(AIFaction.MINING_GUILD)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(1000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1500.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.55,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(DAGGER), 1.0))
				)
			)
			.build()
	)

	val TYPEA21B = registerTemplate(
		builder(
			identifier = "TYPEA21B",
			template = StarshipTemplateRegistry.TYPEA21B,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 500.0
		)
			.addFactionConfiguration(AIFaction.MINING_GUILD)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(1000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1500.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.55,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(DAGGER), 1.0))
				)
			)
			.build()
	)

	val TYPEI41 = registerTemplate(
		builder(
			identifier = "TYPEI41",
			template = StarshipTemplateRegistry.TYPEI41,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 500.0
		)
			.addFactionConfiguration(AIFaction.MINING_GUILD)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.6))
			.addRewardProvider(CreditRewardProviderConfiguration(1000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(1500.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.55,
					delay = 100L,
					broadcastMessage = "$miningGuildMini<${HEColorScheme.HE_MEDIUM_GRAY}> backup request acknowledged. {0} responding at {1}, {3}, in {4}",
					reinforcementShips = listOf(spawnChance(SYSTEM_DEFENSE_FORCES.asSpawnedShip(DAGGER), 1.0))
				)
			)
			.build()
	)

	// END_MINING_GUILD
	// START_TSAII

	val SWARMER = registerTemplate(
		builder(
			identifier = "SWARMER",
			template = StarshipTemplateRegistry.SWARMER,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 1000.0
		)
			.addFactionConfiguration(TSAII_RAIDERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.7))
			.addRewardProvider(CreditRewardProviderConfiguration(2500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.build()
	)

	val SCYTHE = registerTemplate(
		builder(
			identifier = "SCYTHE",
			template = StarshipTemplateRegistry.SCYTHE,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 1000.0
		)
			.addFactionConfiguration(TSAII_RAIDERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.7))
			.addRewardProvider(CreditRewardProviderConfiguration(2500.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.build()
	)

	val RAIDER = registerTemplate(
		builder(
			identifier = "RAIDER",
			template = StarshipTemplateRegistry.RAIDER,
			controllerFactory = AIControllerFactories.gunship,
			engagementRange = 1000.0
		)
			.addFactionConfiguration(TSAII_RAIDERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.7))
			.addRewardProvider(CreditRewardProviderConfiguration(4000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.build()
	)

	val REAVER = registerTemplate(
		builder(
			identifier = "REAVER",
			template = StarshipTemplateRegistry.REAVER,
			controllerFactory = AIControllerFactories.frigate,
			engagementRange = 1000.0
		)
			.addFactionConfiguration(TSAII_RAIDERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.7))
			.addRewardProvider(CreditRewardProviderConfiguration(9000.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.addAdditionalModule(
				BehaviorConfiguration.BasicReinforcementInformation(
					activationThreshold = 0.85,
					delay = 100L,
					broadcastMessage = "<italic><red>Did you really think we would risk this ship without an escort fleet? We'll enjoy looting your corpse!",
					reinforcementShips = listOf(spawnChance(TSAII_RAIDERS.asSpawnedShip(RAIDER), 1.0))
				)
			)
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.70,
					delay = 150L,
					broadcastMessage = null, //hidden extra spawns
				) {
					val locationSupplier = Supplier {it.getCenter().toLocation(it.starship.world)}
					BagSpawner.asReinforcement(
						formatLocationSupplier(locationSupplier, 200.0, 300.0),
						BagSpawner.withFleetScaling(
							StaticIntegerAmount(0),
							locationSupplier,
							shipWeight = 0.4,
							threshold = 8),
						null,
						null,
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(SCYTHE).withRandomRadialOffset(100.0, 200.0, 0.0), 3),
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(RAIDER).withRandomRadialOffset(50.0, 100.0, 0.0), 5),
					)(it)
				})
			.build()
	)

	// Baits
	val BAIT_WAYFINDER = registerTemplate(
		builder(
			identifier = "BAIT_WAYFINDER",
			template = StarshipTemplateRegistry.WAYFINDER,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(400.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.85,
					delay = 5L,
					broadcastMessage = "<italic><red>Gotcha! You hoomies always fall for the bait!",
				) {
					BagSpawner.asReinforcement(
						formatLocationSupplier({ it.getCenter().toLocation(it.starship.world) }, 250.0, 500.0),
						VariableIntegerAmount(10, 15),
						null,
						null,
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(SWARMER).withRandomRadialOffset(100.0, 200.0, 0.0), 1),
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(SCYTHE).withRandomRadialOffset(100.0, 200.0, 0.0), 3),
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(RAIDER).withRandomRadialOffset(50.0, 100.0, 0.0), 5),
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(REAVER).withRandomRadialOffset(0.0, 50.0, 0.0), 10),
					)(it)
				})
			.build()
	)

	val BAIT_SPARROW = registerTemplate(
		builder(
			identifier = "BAIT_SPARROW",
			template = StarshipTemplateRegistry.SPARROW,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(250.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.85,
					delay = 5L,
					broadcastMessage = "<italic><red>Gotcha! You hoomies always fall for the bait!",
				) {
					BagSpawner.asReinforcement(
						formatLocationSupplier({ it.getCenter().toLocation(it.starship.world) }, 250.0, 500.0),
						VariableIntegerAmount(10, 15),
						null,
						null,
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(SWARMER).withRandomRadialOffset(150.0, 200.0, 0.0), 1),
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(SCYTHE).withRandomRadialOffset(75.0, 150.0, 0.0), 3),
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(RAIDER).withRandomRadialOffset(50.0, 75.0, 0.0), 5),
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(REAVER).withRandomRadialOffset(0.0, 50.0, 0.0), 10),
					)(it)
				})
			.build()
	)

	val BAIT_NIMBLE = registerTemplate(
		builder(
			identifier = "BAIT_NIMBLE",
			template = StarshipTemplateRegistry.NIMBLE,
			controllerFactory = AIControllerFactories.passive_cruise,
			engagementRange = 750.0
		)
			.addFactionConfiguration(AIFaction.PERSEUS_EXPLORERS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(250.0))
			.addRewardProvider(AITemplate.KillStreakRewardProviderConfiguration(2500.0))
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.85,
					delay = 5L,
					broadcastMessage = "<italic><red>Gotcha! You hoomies always fall for the bait!",
				) {
					BagSpawner.asReinforcement(
						formatLocationSupplier({ it.getCenter().toLocation(it.starship.world) }, 250.0, 500.0),
						VariableIntegerAmount(11, 15),
						null,
						null,
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(SWARMER).withRandomRadialOffset(150.0, 200.0, 0.0), 1),
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(SCYTHE).withRandomRadialOffset(75.0, 150.0, 0.0), 3),
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(RAIDER).withRandomRadialOffset(50.0, 75.0, 0.0), 5),
						asBagSpawned(TSAII_RAIDERS.asSpawnedShip(REAVER).withRandomRadialOffset(0.0, 50.0, 0.0), 10),
					)(it)
				})
			.build()
	)

	// END_TSAII

	// Abyssal
	// Dredge // Chomper
	val DREDGE = registerTemplate(
		builder(
			identifier = "DREDGE",
			template = StarshipTemplateRegistry.DREDGE,
			controllerFactory = AIControllerFactories.battlecruiser,
			engagementRange = 3000.0
		)
			.addFactionConfiguration(ABYSSAL)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.55))
			.addRewardProvider(CreditRewardProviderConfiguration(3500.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = Material.ROTTEN_FLESH.name, dropChance = 0.5f, amount = VariableIntegerAmount(2, 20)))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.HEAVY_CORE.name, StaticIntegerAmount(1), 0.0125f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.BREEZE_ROD.name, VariableIntegerAmount(1, 2), 0.125f))))
			.build()
	)

	// Emperor // Chomper with tentacles
	val EMPEROR = registerTemplate(
		builder(
			identifier = "EMPEROR",
			template = StarshipTemplateRegistry.EMPEROR,
			controllerFactory = AIControllerFactories.battlecruiser,
			engagementRange = 3000.0
		)
			.addFactionConfiguration(ABYSSAL)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.25))
			.addRewardProvider(CreditRewardProviderConfiguration(7500.0))
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.85,
					delay = 5L,
					broadcastMessage = "<$ABYSSAL_DESATURATED_RED>Feast, my children.",
				) {
					BagSpawner.asReinforcement(
						formatLocationSupplier({ it.getCenter().toLocation(it.starship.world) }, 250.0, 500.0),
						VariableIntegerAmount(2, 3),
						null,
						null,
						asBagSpawned(ABYSSAL.asSpawnedShip(DREDGE).withRandomRadialOffset(50.0, 300.0, 0.0), 1),
					)(it)
				})
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.05f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem("energy_sword_black", StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.NETHER_STAR.name, StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.SNIFFER_EGG.name, StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.HEAVY_CORE.name, StaticIntegerAmount(1), 0.0125f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.BREEZE_ROD.name, VariableIntegerAmount(1, 2), 0.125f))))
			.build()
	)

	// High Priestess // Deer with tentacles
	val HIGH_PRIESTESS = registerTemplate(
		builder(
			identifier = "HIGH_PRIESTESS",
			template = StarshipTemplateRegistry.HIGH_PRIESTESS,
			controllerFactory = AIControllerFactories.corvette,
			engagementRange = 3000.0
		)
			.addFactionConfiguration(ABYSSAL)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.55))
			.addRewardProvider(CreditRewardProviderConfiguration(7500.0))
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.85,
					delay = 5L,
					broadcastMessage = "<$ABYSSAL_DESATURATED_RED>Feast, my children.",
				) {
					BagSpawner.asReinforcement(
						formatLocationSupplier({ it.getCenter().toLocation(it.starship.world) }, 250.0, 500.0),
						VariableIntegerAmount(2, 3),
						null,
						null,
						asBagSpawned(ABYSSAL.asSpawnedShip(DREDGE).withRandomRadialOffset(50.0, 300.0, 0.0), 1),
					)(it)
				})
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.05f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem("energy_sword_black", StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.NETHER_STAR.name, StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.SNIFFER_EGG.name, StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.HEAVY_CORE.name, StaticIntegerAmount(1), 0.0125f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.BREEZE_ROD.name, VariableIntegerAmount(1, 2), 0.125f))))
			.build()
	)

	val GRAFT = registerTemplate(
		builder(
			identifier = "GRAFT",
			template = StarshipTemplateRegistry.GRAFT,
			controllerFactory = AIControllerFactories.battlecruiser,
			engagementRange = 3000.0
		)
			.addFactionConfiguration(ABYSSAL)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.55))
			.addRewardProvider(CreditRewardProviderConfiguration(7500.0))
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.85,
					delay = 5L,
					broadcastMessage = "<$ABYSSAL_DESATURATED_RED>Feast, my children.",
				) {
					BagSpawner.asReinforcement(
						formatLocationSupplier({ it.getCenter().toLocation(it.starship.world) }, 250.0, 500.0),
						VariableIntegerAmount(2, 3),
						null,
						null,
						asBagSpawned(ABYSSAL.asSpawnedShip(DREDGE).withRandomRadialOffset(50.0, 300.0, 0.0), 1),
					)(it)
				})
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.05f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem("energy_sword_black", StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.NETHER_STAR.name, StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.SNIFFER_EGG.name, StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.HEAVY_CORE.name, StaticIntegerAmount(1), 0.0125f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.BREEZE_ROD.name, VariableIntegerAmount(1, 2), 0.125f))))
			.build()
	)

	val CHARM = registerTemplate(
		builder(
			identifier = "CHARM",
			template = StarshipTemplateRegistry.CHARM,
			controllerFactory = AIControllerFactories.battlecruiser,
			engagementRange = 3000.0
		)
			.addFactionConfiguration(ABYSSAL)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.55))
			.addRewardProvider(CreditRewardProviderConfiguration(7500.0))
			.addAdditionalModule(
				BehaviorConfiguration.AdvancedReinforcementInformation(
					activationThreshold = 0.85,
					delay = 5L,
					broadcastMessage = "<$ABYSSAL_DESATURATED_RED>Feast, my children.",
				) {
					BagSpawner.asReinforcement(
						formatLocationSupplier({ it.getCenter().toLocation(it.starship.world) }, 250.0, 500.0),
						VariableIntegerAmount(2, 3),
						null,
						null,
						asBagSpawned(ABYSSAL.asSpawnedShip(DREDGE).withRandomRadialOffset(50.0, 300.0, 0.0), 1),
					)(it)
				})
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 1.05f, amount = StaticIntegerAmount(1)))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem("energy_sword_black", StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.NETHER_STAR.name, StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.SNIFFER_EGG.name, StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.HEAVY_CORE.name, StaticIntegerAmount(1), 0.0125f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.BREEZE_ROD.name, VariableIntegerAmount(1, 2), 0.125f))))
			.build()
	)

	val PUMPKIN_DEVOURER = registerTemplate(
		builder(
			identifier = "DEVOURER",
			template = StarshipTemplateRegistry.PUMPKIN_DEVOURER,
			controllerFactory = AIControllerFactories.frigate,
			engagementRange = 1000.0
		)
			.addFactionConfiguration(PUMPKINS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.55))
			.addRewardProvider(CreditRewardProviderConfiguration(6500.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.ACACIA_SAPLING.name, VariableIntegerAmount(3, 5), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(CustomItemKeys.PUMPKIN_GRENADE.key, VariableIntegerAmount(0, 3), 1.05f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(itemString = CustomItemKeys.SUPERCONDUCTOR.key, dropChance = 0.5f, amount = VariableIntegerAmount(1, 2)))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.RESIN_CLUMP.name, VariableIntegerAmount(5, 7), 0.5f))))
			.build()
	)

	val PUMPKIN_KIN = registerTemplate(
		builder(
			identifier = "KIN",
			template = StarshipTemplateRegistry.PUMPKIN_KIN,
			controllerFactory = AIControllerFactories.frigate,
			engagementRange = 1000.0
		)
			.addFactionConfiguration(PUMPKINS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.35))
			.addRewardProvider(CreditRewardProviderConfiguration(5500.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.ACACIA_SAPLING.name, VariableIntegerAmount(3, 5), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(CustomItemKeys.PUMPKIN_GRENADE.key, VariableIntegerAmount(0, 3), 1.0f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.RESIN_CLUMP.name, VariableIntegerAmount(5, 7), 0.5f))))
			.build()
	)

	val SKUTTLE = registerTemplate(
		builder(
			identifier = "SKUTTLE",
			template = StarshipTemplateRegistry.SKUTTLE,
			controllerFactory = AIControllerFactories.starfighter,
			engagementRange = 1000.0
		)
			.addFactionConfiguration(SKELETONS)
			.addRewardProvider(SLXPRewardProviderConfiguration(0.35))
			.addRewardProvider(CreditRewardProviderConfiguration(700.0))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.BONE.name, VariableIntegerAmount(3, 5), 0.5f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.SKELETON_SKULL.name, StaticIntegerAmount(1), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.PALE_OAK_SAPLING.name, VariableIntegerAmount(3, 5), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.OPEN_EYEBLOSSOM.name, VariableIntegerAmount(3, 5), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.PALE_HANGING_MOSS.name, VariableIntegerAmount(3, 5), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.PALE_MOSS_BLOCK.name, VariableIntegerAmount(3, 5), 0.25f))))
			.addRewardProvider(ItemRewardProviderConfiguration(listOf(DroppedItem(Material.BREEZE_ROD.name, VariableIntegerAmount(1, 2), 0.125f))))
			.build()
	)

	fun registerTemplate(template: AITemplate): AITemplate {
		templates[template.identifier] = template

		return template
	}

	private fun builder(identifier: String, template: StarshipTemplate, controllerFactory: AIControllerFactory, engagementRange: Double): Builder =
		Builder(identifier, controllerFactory, template, engagementRange)

	class Builder(val identifier: String, private val controllerFactory: AIControllerFactory, val template: StarshipTemplate, val engagementRange: Double) {
		private val additionalModules: MutableList<BehaviorConfiguration.AdditionalModule> = mutableListOf()
		private val rewardProviders: MutableList<AITemplate.AIRewardsProviderConfiguration> = mutableListOf()

		private var difficulty: IntegerAmount = StaticIntegerAmount(2)

		fun addRewardProvider(provider: AITemplate.AIRewardsProviderConfiguration): Builder {
			rewardProviders += provider
			return this
		}

		fun addAdditionalModule(module: BehaviorConfiguration.AdditionalModule): Builder {
			additionalModules += module
			return this
		}

		fun addFactionConfiguration(faction: AIFaction): Builder {
			faction.processTemplate(this)

			return this
		}

		fun setDifficulty(difficulty: IntegerAmount): Builder {
			this.difficulty = difficulty
			return this
		}

		fun build(): AITemplate {
			return AITemplate(
				identifier = this.identifier,
				starshipInfo = this.template,
				behaviorInformation = BehaviorConfiguration(
					controllerFactory = this.controllerFactory.identifier,
					engagementRange = this.engagementRange,
					additionalModules = this.additionalModules
				),
				rewardProviders = this.rewardProviders,
				difficulty = difficulty
			)
		}
	}

	/**
	 * Formats a SpawningInformationHolder for the specified template and probability
	 **/
	fun spawnChance(template: SpawnedShip, probability: Double): AITemplate.SpawningInformationHolder = AITemplate.SpawningInformationHolder(template, probability)
}
