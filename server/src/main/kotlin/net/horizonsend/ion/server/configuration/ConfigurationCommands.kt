package net.horizonsend.ion.server.configuration

import co.aikar.commands.PaperCommandManager
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.CommandCompletion
import co.aikar.commands.annotation.CommandPermission
import co.aikar.commands.annotation.Subcommand
import net.horizonsend.ion.common.extensions.information
import net.horizonsend.ion.common.extensions.success
import net.horizonsend.ion.common.utils.text.formatException
import net.horizonsend.ion.server.command.SLCommand
import net.horizonsend.ion.server.configuration.starship.NewStarshipBalancing
import net.horizonsend.ion.server.configuration.starship.StarshipTypeBalancing
import net.horizonsend.ion.server.core.registration.IonRegistries
import net.horizonsend.ion.server.features.ai.spawning.AISpawningManager.schematicCache
import net.horizonsend.ion.server.features.world.generation.generators.configuration.AsteroidConfigurations
import net.horizonsend.ion.server.miscellaneous.utils.Tasks
import org.bukkit.command.CommandSender
import kotlin.reflect.KMutableProperty
import kotlin.reflect.KProperty1
import kotlin.reflect.full.createType
import kotlin.reflect.full.declaredMemberProperties
import kotlin.reflect.full.memberProperties
import kotlin.reflect.jvm.javaType

@CommandAlias("ion")
@CommandPermission("ion.config")
object ConfigurationCommands : SLCommand() {
	private val starshipTypes = NewStarshipBalancing.ShipClasses::class.memberProperties
	private val starshipBalancingOptions = StarshipTypeBalancing::class.memberProperties
	private val starshipDefaultWeapons = ConfigurationFiles.starshipBalancing.get().weaponDefaults.weapons
	private val starshipDefaultCommandBursts = ConfigurationFiles.starshipBalancing.get().commandBurstDefaults.commandBursts

	private val throwableTypes = PVPBalancingConfiguration.Throwables::class.memberProperties
	private val consumableTypes = PVPBalancingConfiguration.Consumables::class.memberProperties
	private val blasterTypes = PVPBalancingConfiguration.EnergyWeapons::class.memberProperties
	private val meleeTypes = PVPBalancingConfiguration.MeleeWeapons::class.memberProperties
	private val armorTypes = PVPBalancingConfiguration.Armor::class.memberProperties
	private val utilityTypes = PVPBalancingConfiguration.UtilityDeployers::class.memberProperties

	override fun onEnable(manager: PaperCommandManager) {
		manager.commandCompletions.registerCompletion("starshipTypes") {
			starshipTypes.map { it.name }
		}

		manager.commandCompletions.registerCompletion("balancingOptions") {
			starshipBalancingOptions.map { it.name }
		}

		manager.commandCompletions.registerCompletion("starshipDefaultWeapons") {
			starshipDefaultWeapons.map { it::class.simpleName }
		}

		manager.commandCompletions.registerCompletion("starshipDefaultCommandBursts") {
			starshipDefaultCommandBursts.map { it::class.simpleName }
		}

		manager.commandCompletions.registerCompletion("throwablesTypes") {
			throwableTypes.map { it.name }
		}

		manager.commandCompletions.registerCompletion("consumablesTypes") {
			consumableTypes.map { it.name }
		}

		manager.commandCompletions.registerCompletion("blasterTypes") {
			blasterTypes.map { it.name }
		}

		manager.commandCompletions.registerCompletion("meleeTypes") {
			meleeTypes.map { it.name }
		}

		manager.commandCompletions.registerCompletion("armorTypes") {
			armorTypes.map { it.name }
		}

		manager.commandCompletions.registerCompletion("utilityTypes") {
			utilityTypes.map { it.name }
		}
	}

	@Subcommand("config get throwables")
	@CommandCompletion("@throwablesTypes property")
	fun getThrowablesProperties(sender: CommandSender, throwableName: String, fieldName: String) = asyncCommand(sender) {
		getConfigProperty(
			sender,
			throwableTypes,
			ConfigurationFiles.pvpBalancing.get().throwables,
			throwableName,
			fieldName
		)
	}

	@Subcommand("config set throwables")
	@CommandCompletion("@throwablesTypes property value")
	fun setThrowablesProperties(sender: CommandSender, throwableName: String, fieldName: String, value: String) = asyncCommand(sender) {
		setConfigProperty(
			sender,
			throwableTypes,
			ConfigurationFiles.pvpBalancing.get().throwables,
			throwableName,
			fieldName,
			value
		)
	}

	@Subcommand("config get consumables")
	@CommandCompletion("@consumablesTypes property")
	fun getConsumablesProperties(sender: CommandSender, consumableName: String, fieldName: String) = asyncCommand(sender) {
		getConfigProperty(
			sender,
			consumableTypes,
			ConfigurationFiles.pvpBalancing.get().consumables,
			consumableName,
			fieldName
		)
	}

	@Subcommand("config set consumables")
	@CommandCompletion("@consumablesTypes property value")
	fun setConsumablesProperties(sender: CommandSender, consumableName: String, fieldName: String, value: String) = asyncCommand(sender) {
		setConfigProperty(
			sender,
			consumableTypes,
			ConfigurationFiles.pvpBalancing.get().consumables,
			consumableName,
			fieldName,
			value
		)
	}

	@Subcommand("config get blaster")
	@CommandCompletion("@blasterTypes property value")
	fun getBlasterProperties(sender: CommandSender, blasterName: String, fieldName: String) = asyncCommand(sender) {
		getConfigProperty(
			sender,
			blasterTypes,
			ConfigurationFiles.pvpBalancing.get().energyWeapons,
			blasterName,
			fieldName
		)
	}

	@Subcommand("config set blaster")
	@CommandCompletion("@blasterTypes property value")
	fun setBlasterProperties(sender: CommandSender, blasterName: String, fieldName: String, value: String) = asyncCommand(sender) {
		setConfigProperty(
			sender,
			blasterTypes,
			ConfigurationFiles.pvpBalancing.get().energyWeapons,
			blasterName,
			fieldName,
			value
		)
	}

	@Subcommand("config get melee")
	@CommandCompletion("@meleeTypes property value")
	fun getMeleeProperties(sender: CommandSender, weaponName: String, fieldName: String) = asyncCommand(sender) {
		getConfigProperty(
			sender,
			meleeTypes,
			ConfigurationFiles.pvpBalancing.get().meleeWeapons,
			weaponName,
			fieldName
		)
	}

	@Subcommand("config set melee")
	@CommandCompletion("@meleeTypes property value")
	fun setMeleeProperties(sender: CommandSender, weaponName: String, fieldName: String, value: String) = asyncCommand(sender) {
		setConfigProperty(
			sender,
			meleeTypes,
			ConfigurationFiles.pvpBalancing.get().meleeWeapons,
			weaponName,
			fieldName,
			value
		)
	}

	@Subcommand("config get armor")
	@CommandCompletion("@armorTypes property value")
	fun getArmorProperties(sender: CommandSender, weaponName: String, fieldName: String) = asyncCommand(sender) {
		getConfigProperty(
			sender,
			armorTypes,
			ConfigurationFiles.pvpBalancing.get().armour,
			weaponName,
			fieldName
		)
	}

	@Subcommand("config set armor")
	@CommandCompletion("@armorTypes property value")
	fun setArmorProperties(sender: CommandSender, weaponName: String, fieldName: String, value: String) = asyncCommand(sender) {
		setConfigProperty(
			sender,
			armorTypes,
			ConfigurationFiles.pvpBalancing.get().armour,
			weaponName,
			fieldName,
			value
		)
	}

	@Subcommand("config get utilityDeployers")
	@CommandCompletion("@utilityTypes property value")
	fun getUtilityProperties(sender: CommandSender, weaponName: String, fieldName: String) = asyncCommand(sender) {
		getConfigProperty(
			sender,
			utilityTypes,
			ConfigurationFiles.pvpBalancing.get().utilityDeployers,
			weaponName,
			fieldName
		)
	}

	@Subcommand("config set utilityDeployers")
	@CommandCompletion("@utilityTypes property value")
	fun setUtilityProperties(sender: CommandSender, weaponName: String, fieldName: String, value: String) = asyncCommand(sender) {
		setConfigProperty(
			sender,
			utilityTypes,
			ConfigurationFiles.pvpBalancing.get().utilityDeployers,
			weaponName,
			fieldName,
			value
		)
	}


	@Subcommand("config get starship weapon default")
	@CommandCompletion("@starshipDefaultWeapons property")
	fun getStarshipWeaponDefaultProperties(sender: CommandSender, weaponName: String, fieldName: String) = asyncCommand(sender) {
		val starshipWeaponBalancing = starshipDefaultWeapons.find { it::class.simpleName == weaponName } ?: fail { "Type $weaponName not found in configuration" }
		val fields = starshipWeaponBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $weaponName's balancing configuration" }

		val value = try { getField(field, starshipWeaponBalancing) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.information("$weaponName property $fieldName: $value")
	}

	@Subcommand("config set starship weapon default")
	@CommandCompletion("@starshipDefaultWeapons property value")
	fun setStarshipWeaponDefaultProperties(sender: CommandSender, weaponName: String, fieldName: String, value: String) = asyncCommand(sender) {
		val starshipWeaponBalancing = starshipDefaultWeapons.find { it::class.simpleName == weaponName } ?: fail { "Type $weaponName not found in configuration" }
		val fields = starshipWeaponBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $weaponName's balancing configuration" }

		try { setField(field, starshipWeaponBalancing, value) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.success("Set $weaponName property $fieldName to $value")
	}

	@Subcommand("config get starship weaponprojectile default")
	@CommandCompletion("@starshipDefaultWeapons property")
	fun getStarshipWeaponProjectileDefaultProperties(sender: CommandSender, weaponName: String, fieldName: String) = asyncCommand(sender) {
		val starshipWeaponBalancing = starshipDefaultWeapons.find { it::class.simpleName == weaponName } ?: fail { "Type $weaponName not found in configuration" }
		val projectileBalancing = starshipWeaponBalancing.projectile
		val fields = projectileBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $weaponName's projectile balancing configuration" }

		val value = try { getField(field, projectileBalancing) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.information("$weaponName's projectile property $fieldName: $value")
	}

	@Subcommand("config set starship weaponprojectile default")
	@CommandCompletion("@starshipDefaultWeapons property value")
	fun setStarshipWeaponProjectileDefaultProperties(sender: CommandSender, weaponName: String, fieldName: String, value: String) = asyncCommand(sender) {
		val starshipWeaponBalancing = starshipDefaultWeapons.find { it::class.simpleName == weaponName } ?: fail { "Type $weaponName not found in configuration" }
		val projectileBalancing = starshipWeaponBalancing.projectile
		val fields = projectileBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $weaponName's projectile balancing configuration" }

		try { setField(field, projectileBalancing, value) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.success("Set $weaponName's projectile property $fieldName to $value")
	}

	@Subcommand("config get starship weapon")
	@CommandCompletion("@starshipTypes @starshipDefaultWeapons property")
	fun getStarshipWeaponClassProperties(sender: CommandSender, starshipClassName: String, weaponName: String, fieldName: String) = asyncCommand(sender) {
		val starshipClass = starshipTypes.find { it.name == starshipClassName } ?: fail { "Type $starshipClassName not found in configuration" }
		val starshipClassBalancing = starshipClass.get(ConfigurationFiles.starshipBalancing.get().shipClasses) as? StarshipTypeBalancing ?: fail { "Balancing configuration for $starshipClassName not found" }

		val weaponOverrides = starshipClassBalancing.weaponOverrides
		val starshipWeaponBalancing = weaponOverrides.find { it::class.simpleName == weaponName } ?: fail { "Type $weaponName not found in starship weapon overrides" }

		val fields = starshipWeaponBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $weaponName's balancing configuration" }

		val value = try { getField(field, starshipWeaponBalancing) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.information("$weaponName property $fieldName for $starshipClassName: $value")
	}

	@Subcommand("config set starship weapon")
	@CommandCompletion("@starshipTypes @starshipDefaultWeapons property value")
	fun setStarshipWeaponClassProperties(sender: CommandSender, starshipClassName: String, weaponName: String, fieldName: String, value: String) = asyncCommand(sender) {
		val starshipClass = starshipTypes.find { it.name == starshipClassName } ?: fail { "Type $starshipClassName not found in configuration" }
		val starshipClassBalancing = starshipClass.get(ConfigurationFiles.starshipBalancing.get().shipClasses) as? StarshipTypeBalancing ?: fail { "Balancing configuration for $starshipClassName not found" }

		val weaponOverrides = starshipClassBalancing.weaponOverrides
		val starshipWeaponBalancing = weaponOverrides.find { it::class.simpleName == weaponName } ?: fail { "Type $weaponName not found in starship weapon overrides" }

		val fields = starshipWeaponBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $weaponName's balancing configuration" }

		try { setField(field, starshipWeaponBalancing, value) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.success("Set $weaponName property $fieldName to $value for $starshipClassName")
	}


	@Subcommand("config get starship weaponprojectile")
	@CommandCompletion("@starshipTypes @starshipDefaultWeapons property")
	fun getStarshipWeaponProjectileClassProperties(sender: CommandSender, starshipClassName: String, weaponName: String, fieldName: String) = asyncCommand(sender) {
		val starshipClass = starshipTypes.find { it.name == starshipClassName } ?: fail { "Type $starshipClassName not found in configuration" }
		val starshipClassBalancing = starshipClass.get(ConfigurationFiles.starshipBalancing.get().shipClasses) as? StarshipTypeBalancing ?: fail { "Balancing configuration for $starshipClassName not found" }

		val weaponOverrides = starshipClassBalancing.weaponOverrides
		val starshipWeaponBalancing = weaponOverrides.find { it::class.simpleName == weaponName } ?: fail { "Type $weaponName not found in starship weapon overrides" }

		val projectileBalancing = starshipWeaponBalancing.projectile

		val fields = projectileBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $weaponName's projectile balancing configuration" }

		val value = try { getField(field, projectileBalancing) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.information("$weaponName's projectile property $fieldName for $starshipClassName: $value")
	}

	@Subcommand("config set starship weaponprojectile")
	@CommandCompletion("@starshipTypes @starshipDefaultWeapons property value")
	fun setStarshipWeaponProjectileClassProperties(sender: CommandSender, starshipClassName: String, weaponName: String, fieldName: String, value: String) = asyncCommand(sender) {
		val starshipClass = starshipTypes.find { it.name == starshipClassName } ?: fail { "Type $starshipClassName not found in configuration" }
		val starshipClassBalancing = starshipClass.get(ConfigurationFiles.starshipBalancing.get().shipClasses) as? StarshipTypeBalancing ?: fail { "Balancing configuration for $starshipClassName not found" }

		val weaponOverrides = starshipClassBalancing.weaponOverrides
		val starshipWeaponBalancing = weaponOverrides.find { it::class.simpleName == weaponName } ?: fail { "Type $weaponName not found in starship weapon overrides" }

		val projectileBalancing = starshipWeaponBalancing.projectile

		val fields = projectileBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $weaponName's projectile balancing configuration" }

		try { setField(field, projectileBalancing, value) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.success("Set $weaponName's projectile property $fieldName to $value for $starshipClassName")
	}

	@Subcommand("config get starship commandburst")
	@CommandCompletion("@starshipTypes @starshipDefaultCommandBursts property")
	fun getStarshipCommandBurstClassProperties(sender: CommandSender, starshipClassName: String, commandBurstName: String, fieldName: String) = asyncCommand(sender) {
		val starshipClass = starshipTypes.find { it.name == starshipClassName } ?: fail { "Type $starshipClassName not found in configuration" }
		val starshipClassBalancing = starshipClass.get(ConfigurationFiles.starshipBalancing.get().shipClasses) as? StarshipTypeBalancing ?: fail { "Balancing configuration for $starshipClassName not found" }

		val commandBurstOverrides = starshipClassBalancing.commandBurstOverrides
		val starshipCommandBurstBalancing = commandBurstOverrides.find { it::class.simpleName == commandBurstName } ?: fail { "Type $commandBurstName not found in starship command burst overrides" }

		val fields = starshipCommandBurstBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $commandBurstName's balancing configuration" }

		val value = try { getField(field, starshipCommandBurstBalancing) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.information("$commandBurstName's projectile property $fieldName for $starshipClassName: $value")
	}

	@Subcommand("config set starship commandburst")
	@CommandCompletion("@starshipTypes @starshipDefaultWeapons property value")
	fun setStarshipCommandBurstClassProperties(sender: CommandSender, starshipClassName: String, commandBurstName: String, fieldName: String, value: String) = asyncCommand(sender) {
		val starshipClass = starshipTypes.find { it.name == starshipClassName } ?: fail { "Type $starshipClassName not found in configuration" }
		val starshipClassBalancing = starshipClass.get(ConfigurationFiles.starshipBalancing.get().shipClasses) as? StarshipTypeBalancing ?: fail { "Balancing configuration for $starshipClassName not found" }

		val weaponOverrides = starshipClassBalancing.commandBurstOverrides
		val starshipCommandBurstBalancing = weaponOverrides.find { it::class.simpleName == commandBurstName } ?: fail { "Type $commandBurstName not found in starship command burst overrides" }

		val fields = starshipCommandBurstBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $commandBurstName's balancing configuration" }

		try { setField(field, starshipCommandBurstBalancing, value) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.success("Set $commandBurstName's projectile property $fieldName to $value for $starshipClassName")
	}

	@Subcommand("config get starship class")
	@CommandCompletion("@starshipTypes property")
	fun getStarshipClassProperties(sender: CommandSender, starshipClassName: String, fieldName: String) = asyncCommand(sender) {
		getConfigProperty(
			sender,
			starshipTypes,
			ConfigurationFiles.starshipBalancing.get().shipClasses,
			starshipClassName,
			fieldName
		)
	}

	@Subcommand("config set starship class")
	@CommandCompletion("@starshipTypes property value")
	fun setStarshipClassProperties(sender: CommandSender, starshipClassName: String, fieldName: String, value: String) = asyncCommand(sender) {
		setConfigProperty(
			sender,
			starshipTypes,
			ConfigurationFiles.starshipBalancing.get().shipClasses,
			starshipClassName,
			fieldName,
			value
		)
	}

	private fun <T : Any> getConfigProperty(sender: CommandSender, collection: Collection<KProperty1<T, *>>, balancingConfiguration: T, typeName: String, fieldName: String) = asyncCommand(sender) {
		val (typeBalancing, field) = getBalancingAndField(collection, typeName, balancingConfiguration, fieldName)

		val value = try { getField(field, typeBalancing) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.information("$typeName property $fieldName: $value")
	}

	private fun <T : Any> setConfigProperty(sender: CommandSender, collection: Collection<KProperty1<T, *>>, balancingConfiguration: T, typeName: String, fieldName: String, value: String) = asyncCommand(sender) {
		val (typeBalancing, field) = getBalancingAndField(collection, typeName, balancingConfiguration, fieldName)

		try { setField(field, typeBalancing, value) } catch (e: Throwable) { fail { "Error: ${e.message}" } }
		sender.success("Set $typeName property $fieldName to $value")
	}

	private fun <T : Any> getBalancingAndField(collection: Collection<KProperty1<T, *>>, typeName: String, balancingConfiguration: T, fieldName: String): Pair<Any, KMutableProperty<*>> {
		val type = collection.find { it.name == typeName } ?: fail { "Type $typeName not found in configuration" }
		val typeBalancing = type.get(balancingConfiguration) ?: fail { "Balancing configuration for $typeName not found" }
		val fields = typeBalancing::class.declaredMemberProperties.filterIsInstance<KMutableProperty<*>>()
		val field = fields.find { it.name == fieldName } ?: fail { "Field $fieldName not found in $typeName's balancing configuration" }
		return Pair(typeBalancing, field)
	}
//
//	@Subcommand("config set starship properties")
//	@CommandCompletion("@starshipTypes @starshipValues @nothing")
//	fun setStarshipProperties(sender: CommandSender, starshipTypeName: String, fieldName: String, value: String) {
//		val starshipType = starshipTypes.find { it.name == starshipTypeName } ?: run {
//			sender.userError("Starship type $starshipTypeName not found")
//			return
//		}
//
//		val field = starshipFields.find { it.name == fieldName } ?: run {
//			sender.userError("Field not found")
//			return
//		}
//
//		val starshipBalancing = starshipType.get(ConfigurationFiles.starshipBalancing()) as? StarshipBalancing ?: return sender.userError("$starshipType is not StarshipBalancing!")
//
//		try { setField(field, starshipBalancing, value) } catch (e: Throwable) { return sender.userError("Error: ${e.message}") }
//
//		sender.success("Set $starshipTypeName's $fieldName to $value")
//	}
//
//	@Subcommand("config set starship weapon")
//	@CommandCompletion("@starshipTypes @weaponTypes @balancingValues @nothing")
//	fun setStarshipWeapons(sender: CommandSender, starshipTypeName: String, weaponName: String, fieldName: String, value: String) {
//		val starshipType = starshipTypes.find { it.name == starshipTypeName } ?: run {
//			sender.userError("Starship type $starshipTypeName not found")
//			return
//		}
//
//		val weaponType = weaponDefaults.find { it.name == weaponName } ?: run {
//			sender.userError("Weapon type $weaponName not found")
//			return
//		}
//
//		val field = weaponFields.find { it.name == fieldName } ?: run {
//			sender.userError("Field not found")
//			return
//		}
//
//		val starshipBalancing = (starshipType.get(ConfigurationFiles.starshipBalancing()) as? StarshipBalancing)?.weapons ?: return sender.userError("$starshipType is not StarshipBalancing!")
//		val weapon = weaponType.get(starshipBalancing) as? StarshipWeapon  ?: return sender.userError("$starshipType is not StarshipBalancing!")
//
//		try { setField(field, weapon, value) } catch (e: Throwable) { return sender.userError("Error: ${e.message}") }
//
//		sender.success("Set $starshipTypeName's $weaponName's $fieldName to $value")
//	}
//
//	private fun setField(field: KMutableProperty<*>, containing: Any, value: String) {
//		when (field.returnType) {
//			Int::class.createType() -> {
//				field.setter.call(containing, value.toInt())
//			}
//
//			Double::class.createType() -> {
//				field.setter.call(containing, value.toDouble())
//			}
//
//			Float::class.createType() -> {
//				field.setter.call(containing, value.toFloat())
//			}
//
//			Long::class.createType() -> {
//				field.setter.call(containing, value.toLong())
//			}
//
//			Boolean::class.createType() -> {
//				field.setter.call(containing, value.toBooleanStrict())
//			}
//
//			String::class.createType() -> {
//				field.setter.call(containing, value)
//			}
//
//			else -> throw NotImplementedError("type is: ${field.returnType.javaType.typeName}, to add in the switch case")
//		}
//	}
//
//
//	@Subcommand("config set starship properties")
//	@CommandCompletion("@starshipTypes @starshipValues @nothing")
//	fun getStarshipProperties(sender: CommandSender, starshipTypeName: String, fieldName: String) {
//		val starshipType = starshipTypes.find { it.name == starshipTypeName } ?: run {
//			sender.userError("Starship type $starshipTypeName not found")
//			return
//		}
//
//		val field = starshipFields.find { it.name == fieldName } ?: run {
//			sender.userError("Field not found")
//			return
//		}
//
//		val starshipBalancing = starshipType.get(ConfigurationFiles.starshipBalancing()) as? StarshipBalancing ?: return sender.userError("$starshipType is not StarshipBalancing!")
//
//		val fieldValue = field.getter.call(starshipBalancing)
//		sender.success("$starshipTypeName's $fieldName is $fieldValue")
//	}
//
//	@Subcommand("config get starship weapon")
//	@CommandCompletion("@starshipTypes @weaponTypes @balancingValues @nothing")
//	fun getStarshipWeapons(sender: CommandSender, starshipTypeName: String, weaponName: String, fieldName: String) {
//		val starshipType = starshipTypes.find { it.name == starshipTypeName } ?: run {
//			sender.userError("Starship type $starshipTypeName not found")
//			return
//		}
//
//		val weaponType = weaponDefaults.find { it.name == weaponName } ?: run {
//			sender.userError("Weapon type $weaponName not found")
//			return
//		}
//
//		val field = weaponFields.find { it.name == fieldName } ?: run {
//			sender.userError("Field not found")
//			return
//		}
//
//		val starshipBalancing = (starshipType.get(ConfigurationFiles.starshipBalancing()) as? StarshipBalancing)?.weapons ?: return sender.userError("$starshipType is not StarshipBalancing!")
//		val weapon = weaponType.get(starshipBalancing) as? StarshipWeapon  ?: return sender.userError("$starshipType is not StarshipBalancing!")
//
//		val fieldValue = field.getter.call(weapon)
//		sender.success("$starshipTypeName's $weaponName's $fieldName is $fieldValue")
//	}

	@Subcommand("config save")
	fun configSave(sender: CommandSender) {
		ConfigurationFiles.saveToDisk()

		sender.success("Saved configs with current runtime values.")
	}

	@Subcommand("config reload")
	fun onConfigReload(sender: CommandSender) {
		Tasks.async {
			kotlin.runCatching { ConfigurationFiles.reload() }.onFailure { sender.sendMessage(formatException(it)) }

			Tasks.sync {
				reloadOthers()

				sender.success("Reloaded configs.")
			}
		}
	}

	@Subcommand("registries reload")
	fun onRegistriesReload(sender: CommandSender) {
		sender.information("Reloading registries")
		Tasks.syncBlocking { IonRegistries.bootstrapAll() }
	}

	private fun reloadOthers() {
		schematicCache.invalidateAll()
		AsteroidConfigurations.reload()
	}

	private fun getField(field: KMutableProperty<*>, containing: Any): Any? {
		when (field.returnType) {
			Int::class.createType() -> {
				return field.getter.call(containing)
			}

			Double::class.createType() -> {
				return field.getter.call(containing)
			}

			Float::class.createType() -> {
				return field.getter.call(containing)
			}

			Long::class.createType() -> {
				return field.getter.call(containing)
			}

			Boolean::class.createType() -> {
				return field.getter.call(containing)
			}

			String::class.createType() -> {
				return field.getter.call(containing)
			}

			else -> throw NotImplementedError("type is: ${field.returnType.javaType.typeName}, to add in the switch case")
		}
	}

	private fun setField(field: KMutableProperty<*>, containing: Any, value: String) {
		when (field.returnType) {
			Int::class.createType() -> {
				field.setter.call(containing, value.toInt())
			}

			Double::class.createType() -> {
				field.setter.call(containing, value.toDouble())
			}

			Float::class.createType() -> {
				field.setter.call(containing, value.toFloat())
			}

			Long::class.createType() -> {
				field.setter.call(containing, value.toLong())
			}

			Boolean::class.createType() -> {
				field.setter.call(containing, value.toBooleanStrict())
			}

			String::class.createType() -> {
				field.setter.call(containing, value)
			}

			else -> throw NotImplementedError("type is: ${field.returnType.javaType.typeName}, to add in the switch case")
		}
	}
}

