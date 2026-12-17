package net.horizonsend.ion.server.features.custom.items.attribute

import net.horizonsend.ion.server.core.registration.keys.CustomItemKeys
import net.horizonsend.ion.server.core.registration.registries.CustomItemRegistry.Companion.customItem
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

class AmmunitionRefillType(identifier: String) : CustomItemAttribute {
	private val customItemKey = if (identifier.startsWith("ion:")) {
		requireNotNull(CustomItemKeys[identifier.removePrefix("ion:")]) { "Unknown refill item: $identifier" }
	} else null
	private val vanillaItem = if (customItemKey == null) {
		ItemStack(requireNotNull(Material.matchMaterial(identifier)) { "Unknown refill material: $identifier" })
	} else null

	val displayName: Component
		get() = customItemKey?.getValue()?.displayName
			?: Component.translatable(checkNotNull(vanillaItem).type.translationKey())

	fun matches(stack: ItemStack): Boolean =
		if (customItemKey != null) stack.customItem?.key == customItemKey else stack.isSimilar(vanillaItem)
}
