package me.zeroeightsix.kami.feature.module

import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.AddCollisionBoxToListEvent
import me.zeroeightsix.kami.event.KamiEvent
import me.zeroeightsix.kami.event.PacketEvent.Send
import me.zeroeightsix.kami.event.TickEvent.InGame
import me.zeroeightsix.kami.mixin.client.IPlayerMoveC2SPacket
import me.zeroeightsix.kami.util.EntityUtil
import me.zeroeightsix.kami.util.Wrapper
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.vehicle.boat.AbstractBoat
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import net.minecraft.util.Mth
@Module.Info(
    name = "Jesus",
    description = "Allows you to walk on water",
    category = Module.Category.MOVEMENT
)
object Jesus : Module() {
    @EventHandler
    private val updateListener = Listener<InGame>(
        {
            val player = it.player
            if (!Freecam.enabled) {
                if (EntityUtil.isInWater(mc.player) && !player.isShiftKeyDown) {
                    EntityUtil.updateVelocityY(mc.player, 0.1)
                    if (player.vehicle != null && player.vehicle !is AbstractBoat) {
                        EntityUtil.updateVelocityY(
                            player.vehicle,
                            0.3
                        )
                    }
                }
            }
        }
    )

    @EventHandler
    var addCollisionBoxToListEventListener =
        Listener(
            { event: AddCollisionBoxToListEvent ->
                if (mc.player != null && event.block is LiquidBlock &&
                    (EntityUtil.isDrivenByPlayer(event.entity) || event.entity === mc.player) &&
                    event.entity !is AbstractBoat &&
                    !mc.player!!.isShiftKeyDown &&
                    mc.player!!.fallDistance < 3 && !EntityUtil.isInWater(mc.player) &&
                    (
                        EntityUtil.isAboveWater(mc.player, false) ||
                            EntityUtil.isAboveWater(mc.player!!.vehicle, false)
                        ) &&
                    isAboveBlock(mc.player, event.pos)
                ) {
                    val axisAlignedBB = WATER_WALK_AA.offset(event.pos)
                    if (event.entityBox.intersects(axisAlignedBB)) event.collidingBoxes.add(axisAlignedBB)
                    event.cancel()
                }
            }
        )

    @EventHandler
    var packetEventSendListener = Listener(
        { event: Send ->
            if (event.era === KamiEvent.Era.PRE &&
                event.packet is ServerboundMovePlayerPacket &&
                EntityUtil.isAboveWater(mc.player, true) &&
                !EntityUtil.isInWater(mc.player) &&
                !isAboveLand(mc.player)
            ) {
                val ticks = mc.player!!.tickCount % 2
                if (ticks == 0) {
                    val xyz = event.packet as IPlayerMoveC2SPacket
                    xyz.y = xyz.y + 0.02
                }
            }
        }
    )

    private val WATER_WALK_AA =
        AABB(0.0, 0.0, 0.0, 1.0, 0.99, 1.0)

    private fun isAboveLand(entity: Entity?): Boolean {
        if (entity == null) return false
        val y = entity.y - 0.01
        for (x in Mth.floor(entity.x) until Mth.ceil(entity.x)) for (
        z in Mth.floor(
            entity.z
        ) until Mth.ceil(entity.z)
        ) {
            val pos = BlockPos(x, Mth.floor(y), z)

            // if (Wrapper.getWorld().getBlockState(pos).getBlock().isFullOpaque(Wrapper.getWorld().getBlockState(pos), EmptyBlockView.INSTANCE, pos)) return true;
            if (Wrapper.getWorld().getBlockState(pos).canOcclude()) return true
        }
        return false
    }

    private fun isAboveBlock(entity: Entity?, pos: BlockPos): Boolean {
        return entity!!.y >= pos.y
    }
}
