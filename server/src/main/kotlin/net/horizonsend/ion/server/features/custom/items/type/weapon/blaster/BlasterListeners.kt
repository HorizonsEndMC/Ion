package net.horizonsend.ion.server.features.custom.items.type.weapon.blaster

import com.destroystokyo.paper.event.server.ServerTickEndEvent
import net.horizonsend.ion.server.IonServer
import net.horizonsend.ion.server.configuration.ConfigurationFiles

import net.horizonsend.ion.common.database.schema.nations.Nation
import net.horizonsend.ion.server.core.registration.registries.CustomItemRegistry.Companion.customItem
import net.horizonsend.ion.server.features.cache.PlayerCache
import net.horizonsend.ion.server.features.custom.items.component.CustomComponentTypes
import net.horizonsend.ion.server.features.world.IonWorld.Companion.hasFlag
import net.horizonsend.ion.server.features.world.WorldFlag
import net.horizonsend.ion.server.listener.SLEventListener
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.block.Action
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.inventory.PrepareItemCraftEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.server.PluginDisableEvent
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import kotlin.math.roundToInt

class BlasterListeners : SLEventListener() {

	@EventHandler
	fun onCombatTick(event: ServerTickEndEvent) {
		Bukkit.getOnlinePlayers().forEach { SniperBlaster.updateMovement(it) }
	}

	@EventHandler
	fun onQuit(event: PlayerQuitEvent) {
		SniperBlaster.clearMovementSlowdown(event.player)
	}

	@EventHandler
	fun onPluginDisable(event: PluginDisableEvent) {
		if (event.plugin == IonServer) Bukkit.getOnlinePlayers().forEach { SniperBlaster.clearMovementSlowdown(it) }
	}

	@EventHandler
	fun onPlayerItemHoldEvent(event: PlayerItemHeldEvent) {
		val itemStack = event.player.inventory.getItem(event.newSlot) ?: return
		val customItem = itemStack.customItem as? Blaster<*> ?: return

		val handling = ConfigurationFiles.pvpBalancing().energyWeapons.handling
		if (handling.readyHasteTicks > 0) {
			event.player.addPotionEffect(PotionEffect(PotionEffectType.HASTE, handling.readyHasteTicks, handling.readyHasteAmplifier, false, false, false))
		}

		val ammunition = customItem.ammoComponent.getAmmo(itemStack)

		event.player.sendActionBar(
			Component.text(
				"Ammo: $ammunition / ${customItem.balancing.capacity}",
				NamedTextColor.RED
			)
		)
	}

	@EventHandler(priority = EventPriority.LOWEST)
	@Suppress("Unused")
	fun onLeftClick(event: PlayerInteractEvent) {
		if (event.item == null) return

		val customItem = event.item?.customItem ?: return
		when (event.action) {
			Action.LEFT_CLICK_AIR, Action.LEFT_CLICK_BLOCK -> {
				if (customItem is Blaster<*>) event.isCancelled = true
			}

			else -> return // Unknown Action Enum - We probably don't care, silently fail
		}
	}

	@EventHandler
	fun onPrepareItemCraftEvent(event: PrepareItemCraftEvent) {
		if (!event.isRepair) return // Will always be a combination of 2 items.

		val craftedItems = event.inventory.matrix.filter { it?.customItem is Magazine }.filterNotNull()

		// Only magazines of the same type accepted
		if (craftedItems.isEmpty() ||
			craftedItems.first().customItem?.identifier != craftedItems.last().customItem?.identifier) {
			event.inventory.result = null
			return
		}

		val resultItem = craftedItems.first().customItem as Magazine
		val totalAmmo = craftedItems.sumOf { resultItem.getComponent(CustomComponentTypes.AMMUNITION_STORAGE).getAmmo(it) }.coerceIn(0..resultItem.balancing.capacity)
		val resultItemStack = resultItem.constructItemStack()
		resultItem.getComponent(CustomComponentTypes.AMMUNITION_STORAGE).setAmmo(resultItemStack, resultItem, totalAmmo)

		event.inventory.result = resultItemStack
	}
}
