package me.zeroeightsix.kami.util

import me.zeroeightsix.kami.mc
import org.joml.Vector4f
import net.minecraft.core.BlockPos
import org.joml.Matrix4f
import net.minecraft.core.Position
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraft.core.Vec3i
operator fun Vec3.not(): Vec3 = this.reverse()
operator fun Vec3.plus(other: Position) = Vec3(this.x + other.x(), this.y + other.y(), this.z + other.z())
operator fun Vec3.plus(other: Double) = Vec3(this.x + other, this.y + other, this.z + other)
operator fun Vec3.minus(other: Vec3) = this + !other
operator fun Vec3.div(other: Position) = Vec3(this.x / other.x(), this.y / other.y(), this.z / other.z())
operator fun Vec3.div(other: Double) = Vec3(this.x / other, this.y / other, this.z / other)

fun Vec3.modified(x: Double? = null, y: Double? = null, z: Double? = null) =
    Vec3(x ?: this.x, y ?: this.y, z ?: this.z)

fun Vec3.interpolated(tickDelta: Double, dV: Vec3) = this + dV.scale(tickDelta - 1)

val Vec3i.asVec3d
    get() = Vec3(this.x.toDouble(), this.y.toDouble(), this.z.toDouble())

val BlockPos.asVec
    get() = Vec3(this.x.toDouble(), this.y.toDouble(), this.z.toDouble())

// unfortunately there are no static extension functions for java classes at this point
fun singleVec(v: Double) = Vec3(v, v, v)

object VectorMath {

    /**
     * Projects a 3D world coordinate onto the screen using the main camera's current view and projection.
     *
     * @return A vector whose `x` and `y` are GUI-scaled screen coordinates, `z` the NDC depth and `w` the
     * distance from the camera, or `null` if the point is behind the camera.
     */
    @JvmStatic
    fun project3Dto2D(position: Vec3): Vector4f? {
        val camera = mc.gameRenderer.mainCamera()
        val mvp = camera.getViewRotationProjectionMatrix(Matrix4f())
        val offset = position.subtract(camera.position())
        val clip = Vector4f(offset.x.toFloat(), offset.y.toFloat(), offset.z.toFloat(), 1f).mul(mvp)
        if (clip.w <= 0f) return null
        val ndcX = clip.x / clip.w
        val ndcY = clip.y / clip.w
        val x = (ndcX + 1f) / 2f * mc.window.guiScaledWidth
        val y = (1f - ndcY) / 2f * mc.window.guiScaledHeight
        if (x.isInfinite() || y.isInfinite() || x.isNaN() || y.isNaN()) return null
        return Vector4f(x, y, clip.z / clip.w, offset.length().toFloat())
    }

    @JvmStatic
    fun divideVec2f(vec: Vec2?, factor: Float): Vec2? {
        if (vec == null) return null
        return Vec2(vec.x / factor, vec.y / factor)
    }
}
