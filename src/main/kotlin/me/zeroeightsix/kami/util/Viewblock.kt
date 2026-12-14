package me.zeroeightsix.kami.util

import me.zeroeightsix.kami.feature.module.Module
import me.zeroeightsix.kami.feature.module.Scaffold.eyesPos
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level
import kotlin.math.atan2
import kotlin.math.sqrt
object Viewblock {
    @JvmStatic
    fun getNeededRotations(player: LocalPlayer, vec: Vec3): FloatArray {
        val eyesPos = player.eyesPos
        val diffX = vec.x - eyesPos.x
        val diffY = vec.y - eyesPos.y
        val diffZ = vec.z - eyesPos.z
        val diffXZ = sqrt(diffX * diffX + diffZ * diffZ)
        val yaw = Math.toDegrees(atan2(diffZ, diffX)).toFloat() - 90f
        val pitch = (-Math.toDegrees(atan2(diffY, diffXZ))).toFloat()
        return floatArrayOf(
            Wrapper.getPlayer().yRot +
                Mth.wrapDegrees(yaw - Wrapper.getPlayer().yRot),
            Wrapper.getPlayer().xRot + Mth
                .wrapDegrees(pitch - Wrapper.getPlayer().xRot)
        )
    }

    @JvmStatic
    fun faceVectorPacketInstant(player: LocalPlayer, vec: Vec3, mc: Minecraft) {
        val rotations = getNeededRotations(player, vec)
        mc.connection!!.send(
            ServerboundMovePlayerPacket.Rot(
                rotations[0],
                rotations[1],
                Wrapper.getPlayer().onGround(),
                Wrapper.getPlayer().horizontalCollision
            )
        )
    }

    @JvmStatic
    fun getIrreplaceableNeighbour(world: Level, blockPos: BlockPos?): Pair<BlockPos, Direction>? {
        if (blockPos == null) return blockPos
        for (side in Direction.values()) {
            val neighbour = blockPos.relative(side)
            if (!world.getBlockState(neighbour).canBeReplaced()) return neighbour to side.opposite
        }
        return null
    }
}
