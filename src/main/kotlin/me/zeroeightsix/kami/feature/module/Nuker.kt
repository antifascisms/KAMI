package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.TickEvent
import me.zeroeightsix.kami.kotlin
import me.zeroeightsix.kami.setting.SettingVisibility
import me.zeroeightsix.kami.util.asVec3d
import me.zeroeightsix.kami.util.singleVec
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.ClipContext
import java.util.stream.Stream
@Module.Info(
    name = "Nuker",
    category = Module.Category.PLAYER,
    description = "Destroys Blocks around the Player"
)
object Nuker : Module() {
    @Setting
    private var usePlayerRange = true

    @Setting
    @SettingVisibility.Method("shouldUseRangeConfig")
    private var hitRange: @Setting.Constrain.Range(min = 0.0, max = 8.0, step = 1.0) Double = 4.0

    @Setting
    private var throughBlocks = false

    @Setting(comment = "Select the best tool for the block being broken")
    private var selectTool = false

    @Setting(comment = "Only break blocks that can be instantly broken")
    private var onlyInstant = false

    @Setting(comment = "Only break blocks above your feet")
    private var flatten = false

    private var progress = 0.0
    private var currentBlock: BlockPos? = null

    private val range
        get() =
            if (usePlayerRange) mc.gameMode?.pickRange?.toDouble() ?: hitRange
            else hitRange

    @Suppress("UNUSED")
    fun shouldUseRangeConfig() = !usePlayerRange

    @EventHandler
    private val updateListener = Listener<TickEvent.InGame>({
        val curRange = range
        instantMineBlocks(it.player, it.world, curRange)

        if (currentBlock == null || !validate(it.player, it.world, currentBlock!!, range))
            currentBlock = nextBlock(it.player, it.world, curRange)

        if (!it.player.isCreative && !onlyInstant) {
            val block = currentBlock ?: return@Listener
            val state = it.world.getBlockState(block)

            if (selectTool)
                AutoTool.equipBestTool(state, block)

            if (progress == 0.0)
                mine(block, true)

            progress += state.calcBlockBreakingDelta(it.player, it.world, block)
            if (progress >= 1.0) {
                mine(block, false)
                progress = 0.0
                currentBlock = null
            }
        }
    })

    private fun getValidBlocks(
        player: LocalPlayer,
        world: ClientLevel,
        range: Double,
        onlyAbove: Boolean
    ): Stream<BlockPos> {
        val topRight = BlockPos(player.position().add(singleVec(range)))
        val bottomLeft = BlockPos(player.position().subtract(range, if (onlyAbove) 0.0 else range, range))

        return BlockPos.stream(BoundingBox(bottomLeft, topRight))
            .filter { validate(player, world, it, range) }
    }

    /**
     * Mines a block using packets
     *
     * @param op if `true`, mining is started. Otherwise, it is stopped.
     */
    private fun mine(block: BlockPos, op: Boolean) {
        mc.connection?.send(
            ServerboundPlayerActionPacket(
                if (op) ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK
                else ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK,
                block,
                Direction.DOWN
            )
        )
    }

    private fun nextBlock(player: LocalPlayer, world: ClientLevel, range: Double) =
        getValidBlocks(player, world, range, this.flatten).findFirst().kotlin

    private fun instantMineBlocks(player: LocalPlayer, world: ClientLevel, range: Double) {
        getValidBlocks(player, world, range, this.flatten)
            .filter { canInstaMine(player, world, it) }
            .forEach { mine(it, true) }
    }

    private fun canInstaMine(player: LocalPlayer, world: ClientLevel, block: BlockPos) =
        player.isCreative || world.getBlockState(block).calcBlockBreakingDelta(player, world, block) >= 1

    private fun validate(player: LocalPlayer, world: ClientLevel, block: BlockPos, range: Double): Boolean {
        val state = world.getBlockState(block)

        val throughBlockCheck =
            throughBlocks ||
                world.raycast(
                    ClipContext(
                        Vec3(player.position().x, player.eyeY, player.position().z),
                        block.asVec3d.add(singleVec(0.5)),
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,
                        player
                    )
                ).blockPos == block

        if (!throughBlockCheck) return false

        return !state.isAir &&
            state.block !is LiquidBlock &&
            block.closerThan(
                player.position(),
                range
            ) &&
            (player.isCreative || state.getDestroySpeed(world, block) >= 0)
    }
}
