package net.horizonsend.ion.server.configuration

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames
import net.horizonsend.ion.server.configuration.PVPBalancingConfiguration.EnergyWeapons.AmmoStorageBalancing
import net.horizonsend.ion.server.configuration.PVPBalancingConfiguration.EnergyWeapons.Balancing
import net.horizonsend.ion.server.configuration.PVPBalancingConfiguration.EnergyWeapons.ProjectileBalancing
import net.horizonsend.ion.server.configuration.starship.StarshipSounds.SoundInfo
import net.horizonsend.ion.server.features.custom.items.type.weapon.WeaponSlot
import net.horizonsend.ion.server.features.nations.gui.item
import net.kyori.adventure.sound.Sound
import kotlin.Int

@Serializable
data class PVPBalancingConfiguration(
	val energyWeapons: EnergyWeapons = EnergyWeapons(),
	val meleeWeapons: MeleeWeapons = MeleeWeapons(),
	val throwables: Throwables = Throwables(),
	val consumables: Consumables = Consumables(),
	val armour: Armor = Armor(),
	val utilityDeployers: UtilityDeployers = UtilityDeployers(),
	val loadout: Loadout = Loadout(),
) {

	@Serializable
	data class Loadout(val slotCapacities: Map<WeaponSlot, Int> = WeaponSlot.entries.associateWith { DEFAULT_SLOT_CAPACITY }) {
		fun capacity(slot: WeaponSlot): Int = (slotCapacities[slot] ?: DEFAULT_SLOT_CAPACITY).coerceAtLeast(0)

		private companion object {
			const val DEFAULT_SLOT_CAPACITY = 1
		}
	}

	@Serializable
	data class MeleeWeapons(
		var energySwordBalancing: MeleeWeaponBalancing = MeleeWeaponBalancing(
			damage = 7.0,
			speedUp = 0.0,
			attackSpeed = -2.4,
			knockback = 0.0,
			entityInteractionRange = 0.0,
			sneakingSpeed = 0.0,
			knockBackResistance = 0.0,
			stepHeight = 0.0,
			blockCooldownTime = 15,
		),
	) {
		@Serializable
		data class MeleeWeaponBalancing(
			var damage: Double, //addition
			var speedUp: Double, //multiplier
			var attackSpeed: Double, //addition
			var knockback: Double, //addition
			var entityInteractionRange: Double,//addition
			var sneakingSpeed: Double,//multiplier
			var knockBackResistance: Double,//addition
			var stepHeight: Double, //addition
			var blockCooldownTime: Int, //setter
		)
	}

	@Serializable
	data class Throwables(
		val detonator: ThrowableBalancing = ThrowableBalancing(
			30.0,
			4.0,
			1.0,
			5,
			30,
			1,
			50,
		),

		val smokeGrenade: ThrowableBalancing = ThrowableBalancing(
			damage = 1.0,
			damageRadius = 4.0,
			throwVelocityMultiplier = 1.15,
			maxHealth = 5,
			maxTicks = 50,
			tickInterval = 1,
			throwCooldownTicks = 25
		),
		val detonatorEffects: DetonatorEffects = DetonatorEffects(),
		val smokeCloud: SmokeCloud = SmokeCloud(),
	) {
		@Serializable
		data class DetonatorEffects(
			val fuseTicks: Int = 20,
			val explosionPower: Float = 1f,
		)

		@Serializable
		data class SmokeCloud(
			val particleCount: Int = 1000,
			val horizontalSpread: Double = 2.0,
			val verticalSpread: Double = 1.0,
			val heightOffset: Double = 1.0,
			val particleSpeed: Double = 0.0,
		)

		@Serializable
		data class ThrowableBalancing(
			var damage: Double,
			var damageRadius: Double,
			var throwVelocityMultiplier: Double,
			var maxHealth: Int,
			var maxTicks: Int,
			var tickInterval: Long,
			var throwCooldownTicks: Int,
		)
	}

	@Serializable
	data class Consumables(
		val healthStim: ConsumableBalancing = ConsumableBalancing(
			timeBetweenConsumption = 300, // Every 20 ticks = 1 second cooldown till able to use again
			potionEffectType = "minecraft:instant_health", // To change effects, just change the name of minecraft:potioneffect
			potionEffectDuration = 1, // For health stim, we don't want to change this
			potionEffectAmplifier = 1, // Starts at 0 (1) | amp 1 = effect strength of 2
			uses = 10,

		),
		val strengthStim: ConsumableBalancing = ConsumableBalancing(
			timeBetweenConsumption = 300, // Every 20 ticks = 1 second cooldown till able to use again
			potionEffectType = "minecraft:strength", // To change effects, just change the name of minecraft:potioneffect
			potionEffectDuration = 200, // Every 20 ticks = 1 second of effects
			potionEffectAmplifier = 0, // Starts at 0 (1) | amp 1 = effect strength of 2
			uses = 10,
		),
		val resistanceStim: ConsumableBalancing = ConsumableBalancing(
			timeBetweenConsumption = 300, // Every 20 ticks = 1 second cooldown till able to use again
			potionEffectType = "minecraft:resistance", // To change effects, just change the name of minecraft:potioneffect
			potionEffectDuration = 200, // Every 20 ticks = 1 second of effects
			potionEffectAmplifier = 0, // Starts at 0 (1) | amp 1 = effect strength of 2
			uses = 10,
		),
	) {
		@Serializable
		data class ConsumableBalancing(
			var timeBetweenConsumption: Int,
			var potionEffectType: String,
			var potionEffectDuration: Int,
			var potionEffectAmplifier: Int,
			var uses: Int,
		)
	}

	@Serializable
	data class Armor(
		val mediumPowerArmor: ArmorBalancing = ArmorBalancing(
			speed = 0.0,
			sneakSpeed = 0.0,
			scale = 0.0,
			entityReach = 0.0,
			blockReach = 0.0,
			armor = 3.0,
			toughness = 0.0,
			knockBackResistance = 0.0,
			power = 50000,
			powerConsumedPerSecond = 4,
			stepHeight = 0.0,
			maxHealth = 0.0,
			jumpStrength = 0.0,
			flyingSpeed = 0.0,
			gravity = 0.0,
			oxygenBonus = 0.0,
			waterMovementEfficiency = 0.0,
			maxPrimaryModules = 1,
		)
	) {
		@Serializable
		data class ArmorBalancing(
			var speed: Double, //Percentage increase or decrease
			var sneakSpeed: Double, //Percentage increase or decrease
			var scale: Double, //Scalar add
			var entityReach: Double, //Scalar add
			var blockReach: Double, //Scalar add
			var armor: Double, //Scalar add
			var toughness: Double, //Scalar add
			var knockBackResistance: Double, //Scalar add x10, 0.2 here is 2 ingame
			var power: Int, //Pure number
			var powerConsumedPerSecond: Int,
			var stepHeight: Double,//Scalar add
			var maxHealth: Double,//Scalar add
			var jumpStrength: Double,//Scalar add
			var flyingSpeed: Double,//Scalar add
			var gravity: Double,//Scalar add
			var oxygenBonus: Double,//Scalar add
			var waterMovementEfficiency: Double,//Scalar add
			var maxPrimaryModules: Int,
		)
	}

	@Serializable
	data class EnergyWeapons(
		val pistol: Singleshot = Singleshot(
			hitscan = true,
			effectiveRange = 30.0,
			damage = 12.0,
			damageFalloffMultiplier = 0.0,
			capacity = 10,
			ammoPerRefill = 20,
			packetsPerShot = 2,
			pitch = 1.0f,
			range = 100.0,
			recoil = 3.0f,
			reload = 15,
			shotSize = 0.5,
			shouldAkimbo = false,
			shouldBypassHitTicks = true,
			shouldHeadshot = false,
			shouldPassThroughEntities = false,
			speed = 7.25,
			timeBetweenShots = 6,
			shotDeviation = 0.0,
			mobDamageMultiplier = 1.0,
			consumesAmmo = false,
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.pistol.reload.start",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.pistol.reload.finish",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo("horizonsend:blaster.pistol.shoot", volume = 1f, source = Sound.Source.PLAYER),
			soundWhizz = SoundInfo("horizonsend:blaster.whizz.standard", volume = 1f, source = Sound.Source.PLAYER),
			soundShell = SoundInfo("horizonsend:blaster.pistol.shell", volume = 1f, source = Sound.Source.PLAYER),
			particleSize = 0.25f,
			soundRange = 50.0,
			magazineIdentifier = "STANDARD_MAGAZINE",
			refillType = "minecraft:lapis_lazuli",
		),
		val revolver: Singleshot = Singleshot(
			hitscan = true,
			effectiveRange = 45.0,
			damage = 30.0,
			damageFalloffMultiplier = 0.0,
			capacity = 6,
			ammoPerRefill = 20,
			packetsPerShot = 2,
			pitch = 1.0f,
			range = 130.0,
			recoil = 0.5f,
			reload = 30,
			shotSize = 0.5,
			shouldAkimbo = false,
			shouldBypassHitTicks = true,
			shouldHeadshot = true,
			shouldPassThroughEntities = true,
			speed = 12.5,
			timeBetweenShots = 18,
			shotDeviation = 0.0,
			mobDamageMultiplier = 1.5,
			consumesAmmo = false,
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.pistol.reload.start",
				volume = 1f,
				pitch = 0.8f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.pistol.reload.finish",
				volume = 1f,
				pitch = 1.1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo(
				"horizonsend:blaster.pistol.shoot",
				volume = 1f,
				pitch = 0.5f,
				source = Sound.Source.PLAYER
			),
			soundWhizz = SoundInfo("horizonsend:blaster.whizz.standard", volume = 1f, source = Sound.Source.PLAYER),
			soundShell = SoundInfo("horizonsend:blaster.pistol.shell", volume = 1f, source = Sound.Source.PLAYER),
			particleSize = 0.30f,
			soundRange = 50.0,
			magazineIdentifier = "STANDARD_MAGAZINE",
			refillType = "minecraft:lapis_lazuli",
		),
		val rifle: Singleshot = Singleshot(
			hitscan = true,
			effectiveRange = 60.0,
			damage = 22.0,
			damageFalloffMultiplier = 0.0,
			capacity = 20,
			ammoPerRefill = 20,
			packetsPerShot = 1,
			pitch = 1f,
			range = 100.0,
			recoil = 1.0f,
			reload = 30,
			shotSize = 0.25,
			shouldAkimbo = false,
			shouldBypassHitTicks = true,
			shouldHeadshot = true,
			shouldPassThroughEntities = false,
			speed = 20.0,
			timeBetweenShots = 8,
			shotDeviation = 0.0,
			mobDamageMultiplier = 2.0,
			consumesAmmo = true,
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.rifle.reload.start",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.rifle.reload.finish",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo("horizonsend:blaster.rifle.shoot", volume = 1f, source = Sound.Source.PLAYER),
			soundWhizz = SoundInfo("horizonsend:blaster.whizz.standard", volume = 1f, source = Sound.Source.PLAYER),
			soundShell = SoundInfo("horizonsend:blaster.rifle.shell", volume = 1f, source = Sound.Source.PLAYER),
			particleSize = 0.25f,
			soundRange = 50.0,
			magazineIdentifier = "STANDARD_MAGAZINE",
			refillType = "minecraft:lapis_lazuli",
		),
		val carbine: Singleshot = Singleshot(
			hitscan = true,
			effectiveRange = 30.0,
			damage = 16.0,
			damageFalloffMultiplier = 0.0,
			capacity = 30,
			ammoPerRefill = 20,
			packetsPerShot = 1,
			pitch = 1f,
			range = 100.0,
			recoil = 1.0f,
			reload = 30,
			shotSize = 0.15,
			shouldAkimbo = false,
			shouldBypassHitTicks = true,
			shouldHeadshot = true,
			shouldPassThroughEntities = false,
			speed = 12.0,
			timeBetweenShots = 5,
			shotDeviation = 0.0,
			mobDamageMultiplier = 2.0,
			consumesAmmo = true,
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.rifle.reload.start",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.rifle.reload.finish",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo("horizonsend:blaster.rifle.shoot", volume = 1f, source = Sound.Source.PLAYER),
			soundWhizz = SoundInfo("horizonsend:blaster.whizz.standard", volume = 1f, source = Sound.Source.PLAYER),
			soundShell = SoundInfo("horizonsend:blaster.rifle.shell", volume = 1f, source = Sound.Source.PLAYER),
			particleSize = 0.25f,
			soundRange = 50.0,
			magazineIdentifier = "STANDARD_MAGAZINE",
			refillType = "minecraft:lapis_lazuli",
		),
		val submachineBlaster: Singleshot = Singleshot(
			hitscan = true,
			effectiveRange = 15.0,
			damage = 10.0,
			damageFalloffMultiplier = 0.0,
			capacity = 45,
			ammoPerRefill = 20,
			packetsPerShot = 1,
			pitch = 2f,
			range = 50.0,
			recoil = 1.0f,
			reload = 45,
			shotSize = 0.125,
			shouldAkimbo = false,
			shouldBypassHitTicks = true,
			shouldHeadshot = true,
			shouldPassThroughEntities = false,
			speed = 8.0,
			timeBetweenShots = 2,
			shotDeviation = 0.0,
			mobDamageMultiplier = 2.0,
			consumesAmmo = true,
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.submachine_blaster.reload.start",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.submachine_blaster.reload.finish",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo(
				"horizonsend:blaster.submachine_blaster.shoot",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundWhizz = SoundInfo("horizonsend:blaster.whizz.standard", volume = 1f, source = Sound.Source.PLAYER),
			soundShell = SoundInfo(
				"horizonsend:blaster.submachine_blaster.shell",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			particleSize = 0.25f,
			soundRange = 50.0,
			magazineIdentifier = "STANDARD_MAGAZINE",
			refillType = "minecraft:lapis_lazuli",
		),
		val sniper: Singleshot = Singleshot(
			hitscan = true,
			effectiveRange = 100.0,
			damage = 60.0,
			damageFalloffMultiplier = 30.0,
			capacity = 5,
			ammoPerRefill = 20,
			packetsPerShot = 5,
			pitch = 0f,
			range = 160.0,
			recoil = 10.0f,
			reload = 120,
			shotSize = 0.0625,
			shouldAkimbo = false,
			shouldBypassHitTicks = false,
			shouldHeadshot = true,
			shouldPassThroughEntities = true,
			speed = 50.0,
			timeBetweenShots = 100,
			shotDeviation = 0.0,
			mobDamageMultiplier = 2.0,
			consumesAmmo = true,
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.sniper.reload.start",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.sniper.reload.finish",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo("horizonsend:blaster.sniper.shoot", volume = 1f, source = Sound.Source.PLAYER),
			soundWhizz = SoundInfo("horizonsend:blaster.whizz.sniper", volume = 1f, source = Sound.Source.PLAYER),
			soundShell = SoundInfo("horizonsend:blaster.sniper.shell", volume = 1f, source = Sound.Source.PLAYER),
			particleSize = 0.5f,
			soundRange = 100.0,
			magazineIdentifier = "SPECIAL_MAGAZINE",
			refillType = "minecraft:emerald",
		),
		val shotgun: Multishot = Multishot(
			hitscan = false,
			effectiveRange = 0.0,
			damage = 10.0,
			damageFalloffMultiplier = 0.25,
			delay = 0,
			capacity = 4,
			ammoPerRefill = 20,
			offsetMax = 0.05,
			packetsPerShot = 2,
			pitch = 0.0f,
			range = 20.0,
			recoil = 0.25f,
			reload = 60,
			shotCount = 10,
			shotSize = 0.15,
			shouldAkimbo = false,
			shouldBypassHitTicks = true,
			shouldHeadshot = false,
			shouldPassThroughEntities = false,
			speed = 6.5,
			timeBetweenShots = 100,
			shotDeviation = 0.1,
			mobDamageMultiplier = 2.0,
			consumesAmmo = true,
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.shotgun.reload.start",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.shotgun.reload.finish",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo("horizonsend:blaster.shotgun.shoot", volume = 1f, source = Sound.Source.PLAYER),
			soundWhizz = SoundInfo("horizonsend:blaster.whizz.standard", volume = 1f, source = Sound.Source.PLAYER),
			soundShell = SoundInfo("horizonsend:blaster.shotgun.shell", volume = 1f, source = Sound.Source.PLAYER),
			particleSize = 0.25f,
			soundRange = 50.0,
			magazineIdentifier = "SPECIAL_MAGAZINE",
			refillType = "minecraft:emerald",
		),

		val cannon: Singleshot = Singleshot(
			hitscan = false,
			effectiveRange = 0.0,
			damage = 0.1,
			explosionPower = 4.0f,
			damageFalloffMultiplier = 0.0,
			capacity = 60,
			ammoPerRefill = 20,
			packetsPerShot = 1,
			pitch = 1f,
			range = 35.0,
			recoil = 1.0f,
			reload = 30,
			shotSize = 0.25,
			shouldAkimbo = false,
			shouldBypassHitTicks = true,
			shouldHeadshot = false,
			shouldPassThroughEntities = false,
			speed = 4.5,
			timeBetweenShots = 15,
			shotDeviation = 0.07,
			mobDamageMultiplier = 2.0,
			consumesAmmo = true,
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.cannon.reload.start",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.cannon.reload.finish",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo("horizonsend:blaster.cannon.shoot", volume = 1f, source = Sound.Source.PLAYER),
			soundWhizz = SoundInfo("horizonsend:blaster.whizz.standard", volume = 1f, source = Sound.Source.PLAYER),
			soundShell = SoundInfo("horizonsend:blaster.sniper.shell", volume = 1f, source = Sound.Source.PLAYER),
			soundRange = 50.0,
			particleSize = 0.80f,
			magazineIdentifier = "STANDARD_MAGAZINE",
			explosiveShot = true,
			refillType = "minecraft:lapis_lazuli",
		),

		val standardMagazine: AmmoStorage = AmmoStorage(
			capacity = 360,
			refillType = "minecraft:lapis_lazuli",
			ammoPerRefill = 20
		),
		val specialMagazine: AmmoStorage = AmmoStorage(
			capacity = 60,
			refillType = "minecraft:emerald",
			ammoPerRefill = 20
		),
		val smokeGrenadeMagazine: AmmoStorage = AmmoStorage(
			capacity = 12,
			refillType = "ion:SMOKE_GRENADE",
			ammoPerRefill = 1
		),
		val detonatorMagazine: AmmoStorage = AmmoStorage(
			capacity = 6,
			refillType = "ion:DETONATOR",
			ammoPerRefill = 1
		),
		val breachingChargeMagazine: AmmoStorage = AmmoStorage(
			capacity = 8,
			refillType = "ion:LOADED_BREACHING_CHARGE",
			ammoPerRefill = 1
		),
		val sniperMovement: SniperMovement = SniperMovement(),
		val handling: BlasterHandling = BlasterHandling(),
	) {
		@Serializable
		@OptIn(ExperimentalSerializationApi::class)
		data class SniperMovement(
			val allowMovementWhileHeld: Boolean = false,
			val heldMovementSpeedMultiplier: Double = 0.2,
			@JsonNames("postShotImmobilizationMillis")
			val postShotSlowdownMillis: Long = 500,
			val postShotMovementSpeedMultiplier: Double = 0.1,
			val groundedOnly: Boolean = true,
		)

		@Serializable
		data class BlasterHandling(
			val readyHasteTicks: Int = 20,
			val readyHasteAmplifier: Int = 5,
		)

		@Serializable
		data class Singleshot(
			override var hitscan: Boolean,
			override var effectiveRange: Double,
			override var damage: Double,
			override var explosionPower: Float = 0f,
			override var damageFalloffMultiplier: Double,
			override var capacity: Int,
			override var ammoPerRefill: Int,
			override var packetsPerShot: Int,
			override var pitch: Float,
			override var range: Double,
			override var recoil: Float,
			override var reload: Int,
			override var shotSize: Double,
			override var shouldAkimbo: Boolean,
			override var shouldBypassHitTicks: Boolean,
			override var shouldHeadshot: Boolean,
			override var shouldPassThroughEntities: Boolean,
			override var particleSize: Float,
			override var speed: Double,
			override var timeBetweenShots: Int,
			override var shotDeviation: Double,
			override var mobDamageMultiplier: Double,
			override var consumesAmmo: Boolean,
			override var displayDurability: Boolean = true,
			override var magazineIdentifier: String,
			override var refillType: String,

			override var soundRange: Double,
			override var soundReloadStart: SoundInfo,
			override var soundReloadFinish: SoundInfo,
			override var soundFire: SoundInfo,
			override var soundWhizz: SoundInfo,
			override var soundShell: SoundInfo,

			override var explosiveShot: Boolean = false
		) : Balancing()

		@Serializable
		data class Multishot(
			var shotCount: Int,
			var offsetMax: Double,
			var delay: Int,
			override var hitscan: Boolean,
			override var effectiveRange: Double,
			override var damage: Double,
			override var explosionPower: Float = 0f,
			override var damageFalloffMultiplier: Double,
			override var capacity: Int,
			override var ammoPerRefill: Int,
			override var packetsPerShot: Int,
			override var pitch: Float,
			override var range: Double,
			override var recoil: Float,
			override var reload: Int,
			override var shotSize: Double,
			override var shouldAkimbo: Boolean,
			override var shouldBypassHitTicks: Boolean,
			override var shouldHeadshot: Boolean,
			override var shouldPassThroughEntities: Boolean,
			override var particleSize: Float,
			override var speed: Double,
			override var timeBetweenShots: Int,
			override var shotDeviation: Double,
			override var mobDamageMultiplier: Double,
			override var consumesAmmo: Boolean,
			override var displayDurability: Boolean = true,
			override var magazineIdentifier: String,
			override var refillType: String,

			override var soundRange: Double,
			override var soundReloadStart: SoundInfo,
			override var soundReloadFinish: SoundInfo,
			override var soundFire: SoundInfo,
			override var soundWhizz: SoundInfo,
			override var soundShell: SoundInfo,

			override var explosiveShot: Boolean = false
		) : Balancing()

		@Serializable
		data class AmmoStorage(
			override var capacity: Int,
			override var refillType: String,
			override var ammoPerRefill: Int,
			override var displayDurability: Boolean = true
		) : AmmoStorageBalancing, AmmoLoaderUsable

		abstract class Balancing : ProjectileBalancing, RangedItemBalancing {
			abstract var packetsPerShot: Int
			abstract var pitch: Float
			abstract var recoil: Float
			abstract var shouldAkimbo: Boolean

			abstract var soundWhizz: SoundInfo
			abstract var soundShell: SoundInfo
		}

		interface RangedItemBalancing : AmmoStorageBalancing {
			var magazineIdentifier: String
			var reload: Int
			var timeBetweenShots: Int
			var consumesAmmo: Boolean
			var soundRange: Double
			var soundFire: SoundInfo
			var soundReloadStart: SoundInfo
			var soundReloadFinish: SoundInfo
		}

		interface ProjectileBalancing {
			val hitscan: Boolean
			val effectiveRange: Double
			var speed: Double
			var damage: Double
			var explosionPower: Float
			var damageFalloffMultiplier: Double
			var shouldPassThroughEntities: Boolean
			var shotSize: Double
			var shouldBypassHitTicks: Boolean
			var range: Double
			var shouldHeadshot: Boolean
			var mobDamageMultiplier: Double
			var shotDeviation: Double
			var explosiveShot: Boolean
			var particleSize: Float
		}

		interface AmmoStorageBalancing : AmmoLoaderUsable {
			var capacity: Int
			var displayDurability: Boolean
		}

		interface AmmoLoaderUsable {
			var refillType: String
			var ammoPerRefill: Int
		}
	}
	@Serializable
	data class UtilityDeployers(
		val smokeLauncher: Launcher = Launcher(
			projectileType = "smokeGrenade",
			capacity = 6,
			ammoPerRefill = 1,
			packetsPerShot = 1,
			pitch = 1f,
			recoil = 1f,
			reload = 100,
			speed = 2.0,
			timeBetweenShots = 60,
			consumesAmmo = true,
			magazineIdentifier = "SMOKE_MAGAZINE",
			refillType = "minecraft:emerald",
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.cannon.reload.start",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.cannon.reload.finish",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo("horizonsend:blaster.cannon.shoot", volume = 1f, source = Sound.Source.PLAYER),
			soundWhizz = SoundInfo("horizonsend:blaster.whizz.standard", volume = 1f, source = Sound.Source.PLAYER),
			soundShell = SoundInfo("horizonsend:blaster.sniper.shell", volume = 1f, source = Sound.Source.PLAYER),
			soundRange = 50.0,
		),
		val detonatorLauncher: Launcher = Launcher(
			projectileType = "detonator",
			capacity = 6,
			ammoPerRefill = 1,
			packetsPerShot = 1,
			pitch = 1f,
			recoil = 1f,
			reload = 100,
			speed = 2.0,
			timeBetweenShots = 60,
			consumesAmmo = true,
			magazineIdentifier = "DETONATOR_MAGAZINE",
			refillType = "minecraft:emerald",
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.cannon.reload.start",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.cannon.reload.finish",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo("horizonsend:blaster.cannon.shoot", volume = 1f, source = Sound.Source.PLAYER),
			soundWhizz = SoundInfo("horizonsend:blaster.whizz.standard", volume = 1f, source = Sound.Source.PLAYER),
			soundShell = SoundInfo("horizonsend:blaster.sniper.shell", volume = 1f, source = Sound.Source.PLAYER),
			soundRange = 50.0,
		),
		val breachingChargeDetonator: RemoteExplosive = RemoteExplosive(
			chargeType = "breachingCharge",
			capacity = 2,
			ammoPerRefill = 1,
			packetsPerShot = 1,
			pitch = 1f,
			reload = 100,
			timeBetweenShots = 60,
			consumesAmmo = true,
			magazineIdentifier = "BREACHING_CHARGE_MAGAZINE",
			refillType = "ion:LOADED_BREACHING_CHARGE",
			soundReloadStart = SoundInfo(
				"horizonsend:blaster.cannon.reload.start",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundReloadFinish = SoundInfo(
				"horizonsend:blaster.cannon.reload.finish",
				volume = 1f,
				source = Sound.Source.PLAYER
			),
			soundFire = SoundInfo(
				"horizonsend:industry.cirfab",
				volume = 1f,
				source = Sound.Source.PLAYER),
			soundRange = 50.0,

		),
	) {

		@Serializable
			data class Launcher(
				var projectileType: String,
				override var capacity: Int,
				override var ammoPerRefill: Int,
				override var packetsPerShot: Int,
				override var pitch: Float,
				override var recoil: Float,
				override var reload: Int,
				override var speed: Double,
				override var timeBetweenShots: Int,
				override var consumesAmmo: Boolean,
				override var displayDurability: Boolean = true,
				override var magazineIdentifier: String,
				override var refillType: String,

				override var soundRange: Double,
				override var soundReloadStart: SoundInfo,
				override var soundReloadFinish: SoundInfo,
				override var soundFire: SoundInfo,
				override var soundWhizz: SoundInfo,
				override var soundShell: SoundInfo,
			) : Launchers()
			@Serializable
			data class RemoteExplosive(
				override var chargeType: String,
				override var capacity: Int,
				override var ammoPerRefill: Int,
				override var packetsPerShot: Int,
				override var pitch: Float,
				override var reload: Int,
				override var timeBetweenShots: Int,
				override var consumesAmmo: Boolean,
				override var displayDurability: Boolean = true,
				override var magazineIdentifier: String,
				override var refillType: String,

				override var soundRange: Double,
				override var soundReloadStart: SoundInfo,
				override var soundReloadFinish: SoundInfo,
				override var soundFire: SoundInfo,
				val shieldDamageMultiplier: Double = 0.25,
				val playerDamage: Double = 4.0,
				val playerDamageRadius: Double = 2.0,
				val placementRange: Double = 5.0,
				val blockDamageRadius: Int = 1,
			) : RemoteExplosives()

		abstract class Launchers : EnergyWeapons.RangedItemBalancing {
			abstract var packetsPerShot: Int
			abstract var pitch: Float
			abstract var recoil: Float
			abstract var speed: Double

			abstract var soundWhizz: SoundInfo
			abstract var soundShell: SoundInfo
		}
		abstract class RemoteExplosives : EnergyWeapons.RangedItemBalancing {
			abstract var chargeType: String
			abstract var packetsPerShot: Int
			abstract var pitch: Float
		}

		}
}
