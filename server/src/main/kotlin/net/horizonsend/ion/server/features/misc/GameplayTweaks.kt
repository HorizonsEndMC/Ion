package net.horizonsend.ion.server.features.misc

import com.destroystokyo.paper.event.player.PlayerElytraBoostEvent
import net.horizonsend.ion.common.utils.text.colors.HEColorScheme
import net.horizonsend.ion.common.utils.text.colors.HEColorScheme.Companion.HE_DARK_ORANGE
import net.horizonsend.ion.server.configuration.ConfigurationFiles
import net.horizonsend.ion.server.core.IonServerComponent
import net.horizonsend.ion.server.features.starship.FLYABLE_BLOCKS
import net.horizonsend.ion.server.features.starship.Mass
import net.horizonsend.ion.server.features.world.IonWorld.Companion.hasFlag
import net.horizonsend.ion.server.features.world.WorldFlag
import net.horizonsend.ion.server.miscellaneous.utils.ANVIL_TYPES
import net.horizonsend.ion.server.miscellaneous.utils.FENCE_TYPES
import net.horizonsend.ion.server.miscellaneous.utils.FENCE_GATE_TYPES
import net.horizonsend.ion.server.miscellaneous.utils.SLAB_TYPES
import net.horizonsend.ion.server.miscellaneous.utils.STAINED_GLASS_PANE_TYPES
import net.horizonsend.ion.server.miscellaneous.utils.STAINED_GLASS_TYPES
import net.horizonsend.ion.server.miscellaneous.utils.STAIR_TYPES
import net.horizonsend.ion.server.miscellaneous.utils.TERRACOTTA_TYPES
import net.horizonsend.ion.server.miscellaneous.utils.TRAPDOOR_TYPES
import net.horizonsend.ion.server.miscellaneous.utils.Tasks
import net.horizonsend.ion.server.miscellaneous.utils.WALL_TYPES
import net.horizonsend.ion.server.miscellaneous.utils.displayNameString
import net.horizonsend.ion.server.miscellaneous.utils.listen
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor
import net.minecraft.world.level.block.StairBlock
import net.minecraft.world.level.block.state.BlockBehaviour
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.block.BlockFace
import org.bukkit.craftbukkit.util.CraftMagicNumbers
import org.bukkit.damage.DamageSource
import org.bukkit.damage.DamageType
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.block.Action
import org.bukkit.event.block.BlockExplodeEvent
import org.bukkit.event.block.BlockFormEvent
import org.bukkit.event.block.BlockPhysicsEvent
import org.bukkit.event.entity.EntityExplodeEvent
import org.bukkit.event.entity.ItemSpawnEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerItemConsumeEvent
import org.bukkit.event.player.PlayerKickEvent
import org.bukkit.event.world.PortalCreateEvent
import org.bukkit.inventory.ItemStack

object GameplayTweaks : IonServerComponent() {
	override fun onEnable() {
		// important: don't use anything from the materials.kt utility class here,
		// in order to avoid this being initialized after that, and that giving wrong blast resistance
		modifyBlastResistance()

		listen<BlockPhysicsEvent> { event -> if (physicsDisabled) event.isCancelled = true }
		listen<ItemSpawnEvent> { event -> event.entity.isInvulnerable = true }

		Tasks.syncRepeat(0L, 10L) {
			damagePlayersAboveMaxHeight()
		}
		if (!ConfigurationFiles.legacySettings().master) {
			Tasks.syncRepeat(0L, 20L) {
				landArenaCleaner()
			}
		}
	}

	private fun damagePlayersAboveMaxHeight() {
		for (player in Bukkit.getOnlinePlayers()) {
			if (player.y < player.world.maxHeight + 64) continue

			player.damage(4.0, DamageSource.builder(DamageType.OUT_OF_WORLD).build())
		}
	}

	@EventHandler
	fun onSnowLayerExist(event: BlockFormEvent) {
		if (event.newState.type == Material.SNOW &&
			FLYABLE_BLOCKS.contains(event.block.getRelative(BlockFace.DOWN).type)
		) {
			event.isCancelled = true
		}
	}

	@EventHandler
	fun onMushroomianPhysics(event: BlockPhysicsEvent) {
		if (event.block.type != Material.BROWN_MUSHROOM_BLOCK && event.block.type != Material.RED_MUSHROOM_BLOCK) {
			return
		}

		event.isCancelled = true
	}

	@EventHandler
	fun onEatGoldApple(event: PlayerItemConsumeEvent) {
		val item = event.item

		when (item.type) {
			Material.GOLDEN_APPLE, Material.ENCHANTED_GOLDEN_APPLE -> item.type = Material.APPLE
			Material.GOLDEN_CARROT -> item.type = Material.CARROT
			else -> return
		}

		event.setItem(item)
	}

	@EventHandler
	fun onPortalCreate(event: PortalCreateEvent) {
		event.isCancelled = true
	}

	@EventHandler
	fun onFireworkBoost(event: PlayerElytraBoostEvent) {
		event.isCancelled = true
	}

	@EventHandler
	fun onPlaceEyeOfEnderInEndPortal(event: PlayerInteractEvent) {
		if (event.action != Action.RIGHT_CLICK_BLOCK) return
		if (event.clickedBlock?.type != Material.END_PORTAL_FRAME) return
		if (event.item?.type != Material.ENDER_EYE) return

		event.isCancelled = true
		event.player.kick(Component.text("You thought you'd be sent to the End, but you got sent to the lobby!", NamedTextColor.RED), PlayerKickEvent.Cause.SPAM)
	}

	private var physicsDisabled = false

	/** Runs the code with all physics events cancelled during its execution. Must be on the main thread. */
	fun withPhysicsDisabled(block: () -> Unit) {
		require(Bukkit.isPrimaryThread())

		physicsDisabled = true

		try {
			block()
		} finally {
			physicsDisabled = false
		}
	}

	private fun modifyBlastResistance() {
		setBlastResistance(Material.OBSIDIAN, 8.0f)
		setBlastResistance(Material.CRYING_OBSIDIAN, 8.0f)
		setBlastResistance(Material.NETHERITE_BLOCK, 8.0f)
		setBlastResistance(Material.BROWN_MUSHROOM_BLOCK, 6.0f)
		setBlastResistance(Material.RED_MUSHROOM_BLOCK, 6.0f)
		setBlastResistance(Material.LAPIS_BLOCK, 6.0f)
		setBlastResistance(Material.FURNACE, 6.0f)
		setBlastResistance(Material.DISPENSER, 6.0f)
		setBlastResistance(Material.IRON_TRAPDOOR, 6.0f)
		setBlastResistance(Material.VAULT, 6.0f)
		STAINED_GLASS_TYPES.forEach { setBlastResistance(it, 6.0f) }
		setBlastResistance(Material.END_STONE, 5.0f)
		setBlastResistance(Material.END_PORTAL_FRAME, 5.0f)
		setBlastResistance(Material.END_STONE_BRICKS, 6.0f)
		setBlastResistance(Material.END_STONE_BRICK_STAIRS, 6.0f)
		setBlastResistance(Material.END_STONE_BRICK_SLAB, 6.0f)
		setBlastResistance(Material.QUARTZ_STAIRS, 6.0f)
		setBlastResistance(Material.SANDSTONE_STAIRS, 6.0f)
		setBlastResistance(Material.RED_SANDSTONE_STAIRS, 6.0f)
		FENCE_TYPES.forEach { setBlastResistance(it, 6.0f) }
		FENCE_GATE_TYPES.forEach { setBlastResistance(it, 6.0f) }
		TERRACOTTA_TYPES.forEach { setBlastResistance(it, 6.0f) }
		SLAB_TYPES.forEach { setBlastResistance(it, 6.0f) }
		STAIR_TYPES.forEach { setBlastResistance(it, 6.0f) }
		STAINED_GLASS_PANE_TYPES.forEach { setBlastResistance(it, 6.0f) }
		TRAPDOOR_TYPES.forEach { setBlastResistance(it, 6.0f)}
		WALL_TYPES.forEach { setBlastResistance(it, 6.0f)}
		ANVIL_TYPES.forEach { setBlastResistance(it, 6.0f)}
		setBlastResistance(Material.ANCIENT_DEBRIS, 6.0f)
		setBlastResistance(Material.NETHERITE_BLOCK, 6.0f)
		setBlastResistance(Material.RESPAWN_ANCHOR, 6.0f)
		setBlastResistance(Material.ENCHANTING_TABLE, 6.0f)
		setBlastResistance(Material.MAGMA_BLOCK, 0.3f)

		// allow underwater explosions, cancel the liquid from actually exploding
		setBlastResistance(Material.WATER, 0.0f)
		setBlastResistance(Material.LAVA, 0.0f)
		listen<EntityExplodeEvent>(priority = EventPriority.LOWEST) { event ->
			event.blockList().removeIf { it.isLiquid }
		}
		listen<BlockExplodeEvent>(priority = EventPriority.LOWEST) { event ->
			event.blockList().removeIf { it.isLiquid }
		}
	}

	private fun setBlastResistance(material: Material, resistance: Float) {
		require(material.isBlock)

		val block = CraftMagicNumbers.getBlock(material)

		val field = BlockBehaviour::class.java.getDeclaredField("explosionResistance")
		field.isAccessible = true
		field.set(block, resistance)

		// For some reason, stairs, and stairs only have a parent block, from which the blast resistance is referenced from.
		if (block is StairBlock) {
			val baseField = StairBlock::class.java.getDeclaredField("base") // Parent block
			baseField.isAccessible = true
			val baseBlock = baseField.get(block)

			field.set(baseBlock, resistance)
		}

//		// ignore if overridden
//		if (Mass[material] != material.blastResistance * Mass.BLAST_RESIST_MASS_MULTIPLIER) {
//			return
//		}

		Mass[material] = resistance * Mass.BLAST_RESIST_MASS_MULTIPLIER
	}

	// LAND ARENA GOON ANNIHILATOR 9000
	/** Removes all annoying custom items people spam chat with in land arena */
	private fun landArenaCleaner() {
		for (player in Bukkit.getOnlinePlayers()) {
			if (player.world.hasFlag(WorldFlag.ARENA)) {
				for (slot in 0 until player.inventory.size) {
					val item = player.inventory.getItem(slot)
					if (item == null || item.isEmpty) continue
					if (isIllegalArenaItem(item)) {
						player.inventory.setItem(slot, null)
						player.sendMessage(text("An illegal item has been removed from your inventory.", HE_DARK_ORANGE))
					}
				}

				val cursorItem = player.itemOnCursor
				if (!cursorItem.isEmpty && isIllegalArenaItem(cursorItem)) {
					player.setItemOnCursor(null)
					player.sendMessage(text("An illegal item has been removed from your inventory.", HE_DARK_ORANGE))
				}
			}
		}
	}

	private fun isIllegalArenaItem(item: ItemStack): Boolean {
		return !item.enchantments.isEmpty()
			|| item.displayNameString.contains("") // HE logo character people love to spam
			|| item.type == Material.MACE
			|| item.type == Material.CROSSBOW
			|| item.type == Material.FIREWORK_ROCKET
			|| item.type == Material.NETHERITE_SWORD
			|| item.type == Material.DIAMOND_SWORD
			|| item.type == Material.IRON_SWORD
			|| item.type == Material.GOLDEN_SWORD
			|| item.type == Material.COPPER_SWORD
			|| item.type == Material.STONE_SWORD
			|| item.type == Material.WOODEN_SWORD
	}
}
