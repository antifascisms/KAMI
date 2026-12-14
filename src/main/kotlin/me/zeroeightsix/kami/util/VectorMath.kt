package me.zeroeightsix.kami.util

import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.multiplyMatrix
import me.zeroeightsix.kami.toScreen
import org.joml.Vector4f
import net.minecraft.core.BlockPos
import org.joml.Matrix4f
import net.minecraft.core.Position
import org.joml.Quaternionf
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraft.core.Vec3i
operator fun Vec3.not(): Vec3 = this.reverse()
operator fun Vec3.plus(other: Position) = Vec3(this.x + other.x, this.y + other.y, this.z + other.z)
operator fun Vec3.plus(other: Double) = Vec3(this.x + other, this.y + other, this.z + other)
operator fun Vec3.minus(other: Vec3) = this + !other
operator fun Vec3.div(other: Position) = Vec3(this.x / other.x, this.y / other.y, this.z / other.z)
operator fun Vec3.div(other: Double) = Vec3(this.x / other, this.y / other, this.z / other)

fun Vec3.modified(x: Double? = null, y: Double? = null, z: Double? = null) =
    Vec3(x ?: this.x, y ?: this.y, z ?: this.z)

fun Vec3.interpolated(tickDelta: Double, dV: Vec3) = this + dV.multiply(tickDelta - 1)

val Vec3i.asVec3d
    get() = Vec3(this.x.toDouble(), this.y.toDouble(), this.z.toDouble())

val BlockPos.asVec
    get() = Vec3(this.x.toDouble(), this.y.toDouble(), this.z.toDouble())

// unfortunately there are no static extension functions for java classes at this point
fun singleVec(v: Double) = Vec3(v, v, v)

object VectorMath {

    /**
     * Projects a 3D world coordinate onto the near plane (screen).
     *
     * @return A vector with 4 components: the `x` and `y` are screen-coordinates, and the `w` value depicts the distance of the world coordinate to the camera.
     */
    @JvmStatic
    fun project3Dto2D(
        position: Vec3,
        modelMatrix: Matrix4f,
        projectionMatrix: Matrix4f
    ): Vector4f? {
        // Let's treat Quaternionf as a 4x1 for convenience

        val quaternion = Quaternionf(
            position.x.toFloat(),
            position.y.toFloat(),
            position.z.toFloat(),
            1.0F
        )

        val out = projectionMatrix.multiplyMatrix(modelMatrix.multiplyMatrix(quaternion))

        // will be <0f if the coordinate was 'behind' the camera, thus returning a mirrored coordinate
        if (out.w <= 0.0f) {
            return null
        }

        val screen = out.toScreen()
        val x = screen.x * mc.window.width
        val y = screen.y * mc.window.height

        return if (x.isInfinite() || y.isInfinite()) {
            null
        } else Vector4f(x, y, screen.z, 1f / (screen.w * 2f))
    }

    @JvmStatic
    fun divideVec2f(vec: Vec2?, factor: Float): Vec2? {
        if (vec == null) return null
        return Vec2(vec.x / factor, vec.y / factor)
    }
}
