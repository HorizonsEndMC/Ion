package net.horizonsend.ion.server.features.multiblock.type.misc

import net.horizonsend.ion.common.extensions.information
import net.horizonsend.ion.common.extensions.userError
import net.horizonsend.ion.server.IonServer
import net.horizonsend.ion.server.features.multiblock.Multiblock
import net.horizonsend.ion.server.features.multiblock.entity.MultiblockEntity
import net.horizonsend.ion.server.features.multiblock.entity.PersistentMultiblockData
import net.horizonsend.ion.server.features.multiblock.manager.MultiblockManager
import net.horizonsend.ion.server.features.multiblock.shape.MultiblockShape
import net.horizonsend.ion.server.features.multiblock.type.DisplayNameMultilblock
import net.horizonsend.ion.server.features.multiblock.type.EntityMultiblock
import net.horizonsend.ion.server.features.multiblock.type.InteractableMultiblock
import net.horizonsend.ion.server.features.transport.inputs.IOData
import net.horizonsend.ion.server.features.world.IonWorld.Companion.ion
import net.horizonsend.ion.server.miscellaneous.utils.AbstractCooldown
import net.horizonsend.ion.server.miscellaneous.utils.Tasks
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.Vec3i
import net.horizonsend.ion.server.miscellaneous.utils.coordinates.blockKey
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.Particle
import org.bukkit.World
import org.bukkit.block.BlockFace
import org.bukkit.block.Sign
import org.bukkit.entity.Player
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.abs

object MobDefender : Multiblock(), EntityMultiblock<MobDefender.MobDefenderEntity>, DisplayNameMultilblock, InteractableMultiblock {
	override val name = "mobdefender"

	override val signText = createSignText(
		line1 = "&cHostile",
		line2 = "&cCreature",
		line3 = "&7Control",
		line4 = "MobDefender Co"
	)

	override val displayName: Component get() = text("Mob Defender")
	override val description: Component get() = text("Prevents hostile mobs from spawning in a 99-block wide cube centered around this multiblock.")

	override fun MultiblockShape.buildStructure() {
		z(-1) {
			y(-1) {
				x(-1).anyStairs()
				x(+0).solidBlock()
				x(+1).anyStairs()
			}

			y(+0) {
				x(-1).anyGlassPane()
				x(+1).anyGlassPane()
			}
		}

		z(+0) {
			y(-1) {
				x(-1).solidBlock()
				x(+0).diamondBlock()
				x(+1).solidBlock()
			}

			y(+0) {
				x(-1).anyGlassPane()
				x(+0).anyGlass()
				x(+1).anyGlassPane()
			}
		}

		z(+1) {
			y(-1) {
				x(-1).anyStairs()
				x(+0).solidBlock()
				x(+1).anyStairs()
			}

			y(+0) {
				x(-1).anyGlassPane()
				x(+1).anyGlassPane()
			}
		}
	}

	override fun onTransformSign(player: Player, sign: Sign) {
		player.information("Created mob defender.")
	}

	private val previewCooldown = object : AbstractCooldown<Pair<UUID, Long>>(5L, TimeUnit.SECONDS) {
		override fun cooldownRejected(player: Pair<UUID, Long>) {
			Bukkit.getPlayer(player.first)?.userError("You're doing that too often!")
		}
	}

	override fun onSignInteract(sign: Sign, player: Player, event: PlayerInteractEvent) {
		if (event.action != Action.RIGHT_CLICK_BLOCK) return

		if (sign.world.name.lowercase().contains("eden")) {
			player.userError("Mob defenders don't work in this world.")
			return
		}

		val (signX, signY, signZ) = Vec3i(sign.location)

		previewCooldown.tryExec(player.uniqueId to blockKey(signX, signY, signZ)) {
			showProtectedArea(player, sign.world, Vec3i(MultiblockEntity.getOriginFromSign(sign).location))
		}
	}

	private fun showProtectedArea(player: Player, world: World, origin: Vec3i) {
		val min = Vec3i(origin.x - 50, origin.y - 49, origin.z - 50)
		val max = Vec3i(origin.x + 49, origin.y + 49, origin.z + 49)

		val outline = mutableSetOf<Vec3i>()
		for (x in min.x..max.x) for (y in listOf(min.y, max.y)) for (z in listOf(min.z, max.z)) outline.add(Vec3i(x, y, z))
		for (y in min.y..max.y) for (x in listOf(min.x, max.x)) for (z in listOf(min.z, max.z)) outline.add(Vec3i(x, y, z))
		for (z in min.z..max.z) for (x in listOf(min.x, max.x)) for (y in listOf(min.y, max.y)) outline.add(Vec3i(x, y, z))

		val barrier = Material.BARRIER.createBlockData()
		val start = System.nanoTime()

		Tasks.bukkitRunnable {
			if (!player.isOnline || player.world != world) {
				cancel()
				return@bukkitRunnable
			}

			for ((x, y, z) in outline) {
				player.spawnParticle(Particle.BLOCK_MARKER, x + 0.5, y + 0.5, z + 0.5, 1, 0.0, 0.0, 0.0, 0.0, barrier, true)
			}

			if (System.nanoTime() - start > TimeUnit.SECONDS.toNanos(10L)) {
				cancel()
			}
		}.runTaskTimer(IonServer, 20, 20)
	}

	fun cancelSpawn(location: Location): Boolean {
		if (location.world.name.lowercase().contains("eden")) return false
		val mobDefenders = location.world.ion.multiblockManager[MobDefenderEntity::class]

		return mobDefenders.asSequence()
			.filter { it.world == location.world }
			.filter {
				val globalVec3i = it.globalVec3i
				abs(location.x - globalVec3i.x) < 50  &&
				abs(location.y - globalVec3i.y) < 50 &&
				abs(location.z - globalVec3i.z) < 50
			}
			.any { it.isIntact() }
	}

	override fun createEntity(manager: MultiblockManager, data: PersistentMultiblockData, world: World, x: Int, y: Int, z: Int, structureDirection: BlockFace): MobDefenderEntity {
		return MobDefenderEntity(manager, x, y, z, world, structureDirection)
	}

	class MobDefenderEntity(
		manager: MultiblockManager,
		x: Int,
		y: Int,
		z: Int,
		world: World,
		signDirection: BlockFace
	) : MultiblockEntity(manager, MobDefender, world, x, y, z, signDirection) {
		override val ioData: IOData = none()

		override fun onLoad() {
			world.ion.multiblockManager.register(this)
		}

		override fun handleRemoval() {
			world.ion.multiblockManager.deregister(this)
		}

		override fun onUnload() {
			world.ion.multiblockManager.deregister(this)
		}
	}
}
