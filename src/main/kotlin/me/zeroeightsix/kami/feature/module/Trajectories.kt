package me.zeroeightsix.kami.feature.module

import com.mojang.blaze3d.platform.GlStateManager.lineWidth
import com.mojang.blaze3d.platform.GlStateManager.rotatef
import com.mojang.blaze3d.platform.GlStateManager.scaled
import com.mojang.blaze3d.platform.GlStateManager.translated
import com.mojang.blaze3d.systems.RenderSystem
import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.EventHook
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.Colour
import me.zeroeightsix.kami.colour
import me.zeroeightsix.kami.event.RenderEvent
import me.zeroeightsix.kami.getInterpolatedPos
import me.zeroeightsix.kami.matrix
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.noBobbingCamera
import me.zeroeightsix.kami.times
import me.zeroeightsix.kami.unreachable
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.item.BowItem
import net.minecraft.world.item.EggItem
import net.minecraft.world.item.EnderpearlItem
import net.minecraft.world.item.ExperienceBottleItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SnowballItem
import net.minecraft.world.item.TridentItem
import net.minecraft.tags.FluidTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.phys.HitResult
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import org.lwjgl.opengl.GL11
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
@Module.Info(
    name = "Trajectories",
    category = Module.Category.RENDER
)
object Trajectories : Module() {

    @Setting
    private var lineColour = Colour(1f, 1f, 1f, 1f)

    private fun LivingEntity.getHeldItem(): ItemStack? {
        return if (isUsingItem) {
            activeItem
        } else {
            getStackInHand(InteractionHand.MAIN_HAND) ?: getStackInHand(InteractionHand.OFF_HAND)
        }
    }

    /**
     * Modified version of [BowItem.getPullProgress]
     *
     * Takes a float instead of int so tickDelta can be used here for interpolation
     */
    private fun getPullProgress(useTicks: Float): Float {
        var f = useTicks / 20.0f
        f = (f * f + f * 2.0f) / 3.0f
        if (f > 1.0f) {
            f = 1.0f
        }
        return f
    }

    @EventHandler
    var worldListener = Listener(
        EventHook<RenderEvent.World> {
            val camera = mc.gameRenderer.camera
            val cX = camera.pos.x
            val cY = camera.pos.y
            val cZ = camera.pos.z

            val tessellator = Tesselator.getInstance()
            val buffer = tessellator.buffer
            val matrices = it.matrixStack

            RenderSystem.shadeModel(GL11.GL_SMOOTH)
            RenderSystem.enableAlphaTest()
            RenderSystem.defaultAlphaFunc()
            RenderSystem.disableTexture()
            RenderSystem.enableDepthTest()
            lineWidth(0.5F)

            noBobbingCamera(matrices) {
                mc.level?.entitiesForRendering()
                    ?.filterIsInstance<LivingEntity>()
                    ?.forEach {
                        val stack = it.getHeldItem() ?: return@forEach
                        val mimic = when (stack.item) {
                            is BowItem, is TridentItem -> {
                                if (!it.isUsingItem) return@forEach

                                val isBow = stack.item is BowItem

                                val power = if (isBow) {
                                    getPullProgress(stack.useDuration - it.useItemRemainingTicks + mc.deltaTracker.getGameTimeDeltaPartialTick(false)) * 3
                                } else {
                                    2.5f + EnchantmentHelper.getRiptide(stack) * 0.5f
                                }

                                val mimic = ProjectileMimic(
                                    mc?.world!!,
                                    it,
                                    if (isBow) {
                                        EntityType.ARROW
                                    } else {
                                        EntityType.TRIDENT
                                    },
                                    if (isBow) {
                                        0.6
                                    } else {
                                        0.99
                                    },
                                    1.0
                                )
                                mimic.setProperties(
                                    it,
                                    it.xRot,
                                    it.yRot,
                                    power
                                )

                                mimic
                            }
                            is SnowballItem, is EggItem, is EnderpearlItem, is ExperienceBottleItem -> {
                                val type = when (stack.item) {
                                    is SnowballItem -> EntityType.SNOWBALL
                                    is EggItem -> EntityType.EGG
                                    is EnderpearlItem -> EntityType.ENDER_PEARL
                                    is ExperienceBottleItem -> EntityType.EXPERIENCE_BOTTLE
                                    else -> unreachable()
                                }

                                val (power, pitchOffset, gravity) = when (stack.item) {
                                    is ExperienceBottleItem -> Triple(0.7f, -20f, 0.06)
                                    else -> Triple(1.5f, 0f, 0.03)
                                }

                                val mimic = ThrowableMimic(mc.level!!, it, type, gravity, 1.0)

                                mimic.setProperties(
                                    it.xRot,
                                    it.yRot,
                                    pitchOffset,
                                    power
                                )

                                mimic
                            }
                            else -> return@forEach
                        }

                        var offset = if (it == mc.player) {
                            Vec3(-0.1, 0.075, 0.0)
                                .xRot((-Math.toRadians(mc.player!!.xRot.toDouble())).toFloat())
                                .yRot((-Math.toRadians(mc.player!!.yRot.toDouble())).toFloat())
                        } else {
                            Vec3(0.0, 0.0, 0.0)
                        }

                        buffer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR)
                        while (!mimic.landed) {
                            buffer.vertex(mimic.x - cX + offset.x, mimic.y - cY + offset.y, mimic.z - cZ + offset.z)
                                .colour(lineColour)
                                .next()
                            mimic.tick()
                            offset *= 0.8
                        }
                        tessellator.draw()

                        mimic.hit?.let { hit ->
                            matrices.matrix {
                                translated(hit.x - cX, hit.y - cY, hit.z - cZ)
                                scaled(mimic.diverged, mimic.diverged, mimic.diverged)
                                mimic.face?.let {
                                    rotatef(-it.toYRot(), 0.0f, 1.0f, 0.0f)
                                    if (it == Direction.DOWN || it == Direction.UP) {
                                        rotatef(90f, 1f, 0f, 0f)
                                    }
                                }

                                RenderSystem.disableCull()
                                RenderSystem.disableDepthTest()

                                // I'd love to use a VBO for this, but I'm not entirely sure how to use minecraft's `VertexBuffer`.
                                with(buffer) {
                                    begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR)

                                    vertex(0.0, 0.0, 0.0).color(1f, 1f, 1f, 0.4f).next()
                                    for (angle in 0..24) {
                                        val angle = (angle.toDouble() / 24.0) * 2 * PI
                                        vertex(sin(angle), cos(angle), 0.0).color(1f, 1f, 1f, 0.4f).next()
                                    }

                                    tessellator.draw()
                                }

                                RenderSystem.enableDepthTest()
                                RenderSystem.enableCull()
                            }
                        }
                    }
            }

            RenderSystem.lineWidth(1.0f)
            RenderSystem.enableBlend()
            RenderSystem.enableTexture()
            RenderSystem.shadeModel(GL11.GL_FLAT)
        }
    )
}

class ProjectileMimic(
    val world: Level,
    val shooter: LivingEntity,
    val type: EntityType<*>,
    private val drag: Double,
    private val _divergence: Double
) :
    TrajectoryMimic {

    override var x = 0.0
    override var y = 0.0
    override var z = 0.0
    override var landed = false
    override var entity: Entity? = null
    override var yaw = 0f
    override var pitch = 0f
    override var prevYaw = 0f
    override var prevPitch = 0f
    override var diverged = 0.0
    override var face: Direction? = null
    override var hit: Vec3? = null

    private lateinit var velocity: Vec3
    private lateinit var boundingBox: AABB
    private val dimensions = type.dimensions
    private var divergence: Double = 0.0

    init {
        val pos = shooter.getInterpolatedPos()
        setPosition(pos.x, pos.y + shooter.eyeHeight - 0.10000000149011612, pos.z)
    }

    override fun tick() {
        var vec3d = velocity

        if (this.xRotO == 0.0f && this.yRotO == 0.0f) {
            correctYawPitch(vec3d)
        }

        if (checkCollision(velocity, shooter, world)) return

        dropPitchAndYaw()

        vec3d = velocity
        val d = vec3d.x
        val e = vec3d.y
        val g = vec3d.z

        x += d
        y += e
        z += g

        diverged += velocity.length() * divergence * 0.007499999832361937

        val h = Mth.sqrt(Entity.getHorizontalDistanceSqr(vec3d))
        yaw = (Mth.atan2(d, g) * 57.2957763671875).toFloat()
        pitch = (Mth.atan2(e, h.toDouble()) * 57.2957763671875).toFloat()

        dropPitchAndYaw()

        val slowdown = if (isInWater(boundingBox)) {
            drag
        } else {
            0.99
        }

        velocity = vec3d.multiply(slowdown).subtract(0.0, 0.05000000074505806, 0.0)
        setPosition(x, y, z)
        landed = landed || y < 0
    }

    fun setProperties(
        user: Entity,
        pitch: Float,
        yaw: Float,
        speed: Float
    ) {
        val i = -Mth.sin(yaw * 0.017453292f) * Mth.cos(pitch * 0.017453292f)
        val j = -Mth.sin(pitch * 0.017453292f)
        val k = Mth.cos(yaw * 0.017453292f) * Mth.cos(pitch * 0.017453292f)

        setVelocity(i.toDouble(), j.toDouble(), k.toDouble(), speed)

        this.setVelocity(i.toDouble(), j.toDouble(), k.toDouble(), speed)
        velocity = velocity.add(user.deltaMovement.x, if (user.onGround()) 0.0 else user.deltaMovement.y, user.deltaMovement.z)

        divergence = _divergence * speed
    }

    private fun setPosition(x: Double, y: Double, z: Double) {
        this.x = x
        this.y = y
        this.z = z
        val f: Float = this.dimensions.width / 2.0f
        val g: Float = this.dimensions.height
        boundingBox = AABB(x - f.toDouble(), y, z - f.toDouble(), x + f.toDouble(), y + g.toDouble(), z + f.toDouble())
    }

    private fun setVelocity(
        x: Double,
        y: Double,
        z: Double,
        speed: Float
    ) {
        val vec3d = Vec3(x, y, z).normalize().multiply(speed.toDouble())
        velocity = vec3d
        correctYawPitch(vec3d)
    }
}

class ThrowableMimic(
    val world: Level,
    private val shooter: LivingEntity,
    val type: EntityType<*>,
    private val gravity: Double,
    private val _divergence: Double
) : TrajectoryMimic {

    override var x = 0.0
    override var y = 0.0
    override var z = 0.0
    override var yaw = 0f
    override var pitch = 0f
    override var prevYaw = 0f
    override var prevPitch = 0f
    override var landed = false
    override var entity: Entity? = null
    override var diverged = 0.0
    override var face: Direction? = null
    override var hit: Vec3? = null

    private lateinit var velocity: Vec3
    private lateinit var boundingBox: AABB
    private val dimensions = type.dimensions
    private var divergence: Double = 0.0

    init {
        val pos = shooter.getInterpolatedPos()
        setPosition(pos.x, pos.y + shooter.eyeHeight.toDouble() - 0.10000000149011612, pos.z)
    }

    private fun setPosition(x: Double, y: Double, z: Double) {
        this.x = x
        this.y = y
        this.z = z
        val f = dimensions.width / 2.0f
        val g = dimensions.height
        boundingBox = AABB(x - f.toDouble(), y, z - f.toDouble(), x + f.toDouble(), y + g.toDouble(), z + f.toDouble())
    }

    private fun setVelocity(
        x: Double,
        y: Double,
        z: Double,
        speed: Float
    ) {
        val vec3d = Vec3(x, y, z).normalize().multiply(speed.toDouble())
        velocity = vec3d
        correctYawPitch(vec3d)
    }

    fun setProperties(
        pitch: Float,
        yaw: Float,
        pitchOffset: Float,
        power: Float
    ) {
        val i = -Mth.sin(yaw * 0.017453292f) * Mth.cos(pitch * 0.017453292f)
        val j = -Mth.sin((pitch + pitchOffset) * 0.017453292f)
        val k = Mth.cos(yaw * 0.017453292f) * Mth.cos(pitch * 0.017453292f)
        this.setVelocity(i.toDouble(), j.toDouble(), k.toDouble(), power)
        divergence = power * _divergence
//        velocity = velocity.add(shooter.deltaMovement.x, if (shooter.onGround) 0.0 else shooter.deltaMovement.y, shooter.deltaMovement.z)
        velocity = velocity.add(0.0, if (shooter.onGround()) 0.0 else shooter.deltaMovement.y, 0.0)
    }

    override fun tick() {
        val box: AABB = boundingBox.expandTowards(velocity).inflate(1.0)
        val collisions =
            world.getOtherEntities(null, box) { entityx: Entity -> !entityx.isSpectator && entityx.isPickable() }
                .filterNot { it.isSpectator || !it.isPickable() || it == shooter }

        if (collisions.isNotEmpty()) {
            landed = true
            entity = collisions.first()
            return
        }

        if (checkCollision(velocity, shooter, world)) return

        val vec3d: Vec3 = velocity

        diverged += vec3d.length() * divergence * 0.007499999832361937

        x += vec3d.x
        y += vec3d.y
        z += vec3d.z
        val f = Mth.sqrt(Entity.getHorizontalDistanceSqr(vec3d))
        yaw = (Mth.atan2(vec3d.x, vec3d.z) * 57.2957763671875).toFloat()
        pitch = (Mth.atan2(vec3d.y, f.toDouble()) * 57.2957763671875).toFloat()

        dropPitchAndYaw()

        val slowdown = if (isInWater(boundingBox)) {
            0.8
        } else {
            0.99
        }

        velocity = vec3d.multiply(slowdown).subtract(0.0, gravity, 0.0)
        setPosition(x, y, z)
        landed = landed || y < 0
    }
}

interface TrajectoryMimic {

    var x: Double
    var y: Double
    var z: Double

    var yaw: Float
    var pitch: Float
    var prevYaw: Float
    var prevPitch: Float

    var landed: Boolean
    var entity: Entity?
    var face: Direction?
    var hit: Vec3?

    var diverged: Double

    fun tick()

    fun isInWater(box: AABB): Boolean {
        val box = box.deflate(0.001)
        val i = Mth.floor(box.minX)
        val j = Mth.ceil(box.maxX)
        val k = Mth.floor(box.minY)
        val l = Mth.ceil(box.maxY)
        val m = Mth.floor(box.minZ)
        val n = Mth.ceil(box.maxZ)
        val pooledMutable = BlockPos.MutableBlockPos()
        try {
            for (p in i until j) {
                for (q in k until l) {
                    for (r in m until n) {
                        pooledMutable.set(p, q, r)
                        val fluidState: FluidState? = mc.level?.getFluidState(pooledMutable)
                        if (fluidState != null) {
                            if (fluidState.isIn(FluidTags.WATER)) {
                                val e =
                                    (
                                        q.toFloat() + fluidState.getHeight(
                                            mc.level,
                                            pooledMutable
                                        )
                                        ).toDouble()
                                if (e >= box.minY) {
                                    return true
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Throwable) {
        } finally {
        }

        return false
    }

    fun correctYawPitch(vec3d: Vec3) {
        val f = Mth.sqrt(Entity.getHorizontalDistanceSqr(vec3d))
        this.yRot = (Mth.atan2(vec3d.x, vec3d.z) * 57.2957763671875).toFloat()
        this.xRot = (Mth.atan2(vec3d.y, f.toDouble()) * 57.2957763671875).toFloat()
        this.yRotO = this.yRot
        this.xRotO = this.xRot
    }

    fun dropPitchAndYaw() {
        while (pitch - prevPitch < -180.0f) {
            prevPitch -= 360.0f
        }
        while (pitch - prevPitch >= 180.0f) {
            prevPitch += 360.0f
        }
        while (yaw - prevYaw < -180.0f) {
            prevYaw -= 360.0f
        }
        while (yaw - prevYaw >= 180.0f) {
            prevYaw += 360.0f
        }
        pitch = Mth.lerp(0.2f, prevPitch, pitch)
        yaw = Mth.lerp(0.2f, prevYaw, yaw)
    }

    fun checkCollision(velocity: Vec3, shooter: Entity, world: Level): Boolean {
        val here = Vec3(this.x, this.y, this.z)
        val next = here.add(velocity)
        val traceContext = ClipContext(
            here,
            next,
            ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,
            shooter
        )
        val trace = world.raycast(traceContext)

        if (trace.type != HitResult.Type.MISS) {
            face = trace.side
            hit = trace.pos
            this.landed = true
            return true
        }
        return false
    }
}
