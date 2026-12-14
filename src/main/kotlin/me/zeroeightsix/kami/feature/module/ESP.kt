package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.Colour
import me.zeroeightsix.kami.event.ChunkEvent
import me.zeroeightsix.kami.event.EntityOutlineEvent
import me.zeroeightsix.kami.event.RenderEvent
import me.zeroeightsix.kami.event.TickEvent
import me.zeroeightsix.kami.gui.ImguiDSL.button
import me.zeroeightsix.kami.setting.GenerateType
import me.zeroeightsix.kami.setting.ImGuiExtra
import me.zeroeightsix.kami.target.BlockCategory
import me.zeroeightsix.kami.target.BlockEntityCategory
import me.zeroeightsix.kami.target.BlockEntitySupplier
import me.zeroeightsix.kami.target.BlockSupplier
import me.zeroeightsix.kami.target.EntityCategory
import me.zeroeightsix.kami.target.EntitySupplier
import me.zeroeightsix.kami.wrapDisabled
import net.minecraft.core.BlockPos
import net.minecraft.gizmos.GizmoStyle
import net.minecraft.gizmos.Gizmos
import net.minecraft.resources.Identifier
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.phys.AABB
import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Listener as FiberListener

/**
 * Entities are highlighted with the vanilla glowing outline (recoloured through [EntityOutlineEvent]).
 * Block entities and blocks are drawn as boxes through walls.
 */
@Module.Info(
    name = "ESP",
    description = "Draws outlines around targeted entities, blocks, or block entities",
    category = Module.Category.RENDER
)
object ESP : Module() {

    @Setting(name = "Entities")
    var entityTargets = EntitySupplier(
        mapOf(
            EntityCategory.ALL_PLAYERS to Colour.WHITE
        ),
        mapOf()
    )

    @Setting(name = "Block entities")
    var blockEntityTargets = BlockEntitySupplier(
        mapOf(
            BlockEntityCategory.CHESTS to Colour(1f, 0.92f, 0.81f, 0.28f) // Gold brownish
        ),
        mapOf()
    )

    @Transient
    var blocksChanged = false

    @Setting(name = "Blocks")
    @ImGuiExtra.Post("applyBlocksImGui")
    var blockTargets = BlockSupplier(
        mapOf(),
        mapOf(
            BlockSupplier.SpecificBlock(Identifier.fromNamespaceAndPath("minecraft", "diamond_block")) to ESPTarget(outline = true)
        )
    )

    @Setting(comment = "Maximum number of highlighted blocks drawn per frame")
    var maxBlocks: @Setting.Constrain.Range(min = 16.0, max = 16384.0, step = 16.0) Int = 2048

    /** Highlighted block positions per chunk, keyed by [ChunkPos.pack]. */
    private val blockCache = HashMap<Long, List<Pair<BlockPos, ESPTarget>>>()
    private var rescanTimer = 0

    @FiberListener("Blocks")
    fun onBlocksChanged(new: BlockSupplier<ESPTarget>) {
        blocksChanged = true
    }

    @Suppress("unused")
    fun applyBlocksImGui() {
        wrapDisabled(!blocksChanged) {
            button("Reload") {
                blocksChanged = false
                rescanAll()
            }
        }
    }

    override fun onEnable() {
        rescanAll()
    }

    override fun onDisable() {
        blockCache.clear()
    }

    private fun scan(chunk: ChunkAccess) {
        val pos = chunk.pos
        val found = ArrayList<Pair<BlockPos, ESPTarget>>()
        if (blockTargets.enumTargets.isNotEmpty() || blockTargets.specificTargets.isNotEmpty()) {
            chunk.sections.forEachIndexed { index, section ->
                if (section.hasOnlyAir() || !section.maybeHas { blockTargets[it.block] != null }) return@forEachIndexed
                val baseY = chunk.getSectionYFromSectionIndex(index) * 16
                for (y in 0 until 16) for (z in 0 until 16) for (x in 0 until 16) {
                    val target = blockTargets[section.getBlockState(x, y, z).block] ?: continue
                    found += BlockPos(pos.x * 16 + x, baseY + y, pos.z * 16 + z) to target
                }
            }
        }
        if (found.isEmpty()) blockCache.remove(pos.pack()) else blockCache[pos.pack()] = found
    }

    private fun rescanAll() {
        blockCache.clear()
        val level = mc.level ?: return
        val player = mc.player ?: return
        val centre = ChunkPos.containing(player.blockPosition())
        val radius = mc.options.effectiveRenderDistance
        for (x in centre.x - radius..centre.x + radius) for (z in centre.z - radius..centre.z + radius) {
            level.chunkSource.getChunkNow(x, z)?.let(::scan)
        }
    }

    @EventHandler
    private val chunkLoadListener = Listener<ChunkEvent.Load>({ event -> event.chunk?.let(::scan) })

    @EventHandler
    private val chunkUnloadListener = Listener<ChunkEvent.Unload>({ event ->
        event.chunk?.let { blockCache.remove(it.pos.pack()) }
    })

    @EventHandler
    private val tickListener = Listener<TickEvent.InGame>({ event ->
        // Blocks change without a chunk reload, so periodically rescan the chunks right around the player.
        if (++rescanTimer < 20) return@Listener
        rescanTimer = 0
        val centre = ChunkPos.containing(event.player.blockPosition())
        for (x in centre.x - 2..centre.x + 2) for (z in centre.z - 2..centre.z + 2) {
            event.world.chunkSource.getChunkNow(x, z)?.let(::scan)
        }
    })

    @EventHandler
    private val outlineListener = Listener<EntityOutlineEvent>({ event ->
        if (event.entity == mc.player && !mc.gameRenderer.mainCamera().isDetached) return@Listener
        entityTargets[event.entity]?.let { colour ->
            // Outline colours must be opaque, or the outline is not drawn at all
            event.colour = colour.asARGB() or (0xFF shl 24)
        }
    })

    @EventHandler
    private val worldListener = Listener<RenderEvent.World>({
        val player = mc.player ?: return@Listener

        blockEntityTargets.targets.forEach { (blockEntity, colour) ->
            Gizmos.cuboid(
                blockEntity.blockPos,
                GizmoStyle.strokeAndFill(colour.withAlpha(1f).asARGB(), 1.5f, colour.withAlpha(colour.a * 0.3f).asARGB())
            ).setAlwaysOnTop()
        }

        val eye = player.eyePosition
        blockCache.values.asSequence().flatten()
            .sortedBy { (pos, _) -> pos.distToCenterSqr(eye) }
            .take(maxBlocks)
            .forEach { (pos, target) -> target.draw(pos) }
    })

    @GenerateType
    class ESPTarget(var solid: Boolean = true, var outline: Boolean = false, var outlineColour: Colour = Colour.WHITE) {
        fun draw(pos: BlockPos) {
            val style = when {
                solid && outline -> GizmoStyle.strokeAndFill(outlineColour.withAlpha(1f).asARGB(), 1.5f, outlineColour.withAlpha(0.3f).asARGB())
                solid -> GizmoStyle.fill(outlineColour.withAlpha(0.3f).asARGB())
                outline -> GizmoStyle.stroke(outlineColour.withAlpha(1f).asARGB(), 1.5f)
                else -> return
            }
            Gizmos.cuboid(AABB(pos), style).setAlwaysOnTop()
        }
    }
}
