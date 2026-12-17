package net.horizonsend.ion.server.features.custom.items.type.weapon

import net.minecraft.core.component.DataComponents
import net.horizonsend.ion.server.configuration.ConfigurationFiles
import net.horizonsend.ion.server.core.registration.registries.CustomItemRegistry.Companion.customItem
import net.horizonsend.ion.server.listener.SLEventListener
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.Tag
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityPickupItemEvent
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.CraftItemEvent
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCreativeEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.inventory.ItemStack

object WeaponLoadoutListener : SLEventListener() {
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	fun onPickup(event: EntityPickupItemEvent) {
		val player = event.entity as? Player ?: return
		if (exceedsLimit(player, event.item.itemStack)) event.isCancelled = true
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	fun onInventoryClick(event: InventoryClickEvent) {
		val player = event.whoClicked as? Player ?: return
		val inventory = event.clickedInventory ?: return
		val intoPlayerInventory = inventory == player.inventory
		val current = event.currentItem
		val cursor = event.cursor

		if (event is InventoryCreativeEvent) {
			if (intoPlayerInventory && exceedsLimit(player, cursor, removed = current)) event.isCancelled = true
			return
		}

		val blocked = when (event.action) {
			InventoryAction.MOVE_TO_OTHER_INVENTORY -> !intoPlayerInventory && (
				exceedsLimit(player, current) || shouldTakeCraftResultOneAtATime(event, player)
			)
			InventoryAction.HOTBAR_SWAP-> {
				if (intoPlayerInventory) return
				val outgoing = when {
					event.click == ClickType.SWAP_OFFHAND -> player.inventory.itemInOffHand
					event.hotbarButton >= 0 -> player.inventory.getItem(event.hotbarButton)
					else -> null
				}
				val removed = outgoing.takeIf { event.action == InventoryAction.HOTBAR_SWAP }
				exceedsLimit(player, current, removed = removed)
			}
			InventoryAction.PLACE_ALL, InventoryAction.PLACE_SOME, InventoryAction.PLACE_ONE -> {
				val amount = if (event.action == InventoryAction.PLACE_ONE) 1 else {
					cursor.amount.coerceAtMost(cursor.maxStackSize - (current?.amount ?: 0))
				}
				intoPlayerInventory && exceedsLimit(player, cursor, amount)
			}
			InventoryAction.SWAP_WITH_CURSOR -> intoPlayerInventory && exceedsLimit(player, cursor, removed = current)
			InventoryAction.PLACE_FROM_BUNDLE -> intoPlayerInventory && exceedsLimit(player, bundleItemToPlace(cursor))
			else -> false
		}
		if (blocked) event.isCancelled = true
	}

	private fun bundleItemToPlace(bundle: ItemStack): ItemStack? {
		val contents = CraftItemStack.asNMSCopy(bundle).get(DataComponents.BUNDLE_CONTENTS) ?: return null
		if (contents.size() == 0) return null
		val index = contents.getSelectedItem().takeIf { it in 0 until contents.size() } ?: 0
		return CraftItemStack.asBukkitCopy(contents.getItemUnsafe(index))
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	fun onInventoryDrag(event: InventoryDragEvent) {
		val player = event.whoClicked as? Player ?: return
		val incoming = event.oldCursor
		if (slotFor(incoming) == null) return
		val added = event.newItems.entries.sumOf { (rawSlot, stack) ->
			if (event.view.getInventory(rawSlot) != player.inventory) 0 else {
				stack.amount - (event.view.getItem(rawSlot)?.amount ?: 0)
			}
		}
		if (exceedsLimit(player, incoming, added)) event.isCancelled = true
	}

	private fun shouldTakeCraftResultOneAtATime(event: InventoryClickEvent, player: Player): Boolean {
		if (event !is CraftItemEvent || slotFor(event.currentItem) == null) return false
		player.sendActionBar(Component.text("Take this crafting result one at a time."))
		return true
	}

	private fun exceedsLimit(
		player: Player,
		incoming: ItemStack?,
		amount: Int = incoming?.amount ?: 0,
		removed: ItemStack? = null,
	): Boolean {
		if (incoming == null || amount <= 0) return false
		val slot = slotFor(incoming) ?: return false
		val key = if (slot.perItemType) incoming.customItem?.key else null
		fun count(item: ItemStack?): Int {
			if (item == null || slotFor(item) != slot || (key != null && item.customItem?.key != key)) return 0
			return item.amount
		}

		val added = amount - count(removed)
		return added > 0 && player.inventory.contents.sumOf(::count) + added > ConfigurationFiles.pvpBalancing().loadout.capacity(slot)
	}

	private fun slotFor(item: ItemStack?): WeaponSlot? {
		val type = item?.type ?: return null
		val customItem = item.customItem
		if (customItem != null) return customItem.weaponSlot
		return if (Tag.ITEMS_SWORDS.isTagged(type) || Tag.ITEMS_SPEARS.isTagged(type) || type == Material.MACE || type == Material.TRIDENT) {
			WeaponSlot.MELEE
		} else null
	}
}
