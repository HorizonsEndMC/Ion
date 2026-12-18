package net.horizonsend.ion.server.features.custom.items.type.weapon

enum class WeaponSlot(val perItemType: Boolean = false) {
	MELEE,
	PRIMARY,
	SECONDARY,
	TERTIARY,
	LAUNCHER,
	MAGAZINE(perItemType = true),
	STIM,
}
