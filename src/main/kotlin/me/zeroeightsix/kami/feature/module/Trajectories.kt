package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.EventHook
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.Colour
import me.zeroeightsix.kami.event.RenderEvent
import me.zeroeightsix.kami.getInterpolatedPos
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.times
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.gizmos.Gizmos
import net.minecraft.tags.FluidTags
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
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
            useItem
        } else {
            getItemInHand(InteractionHand.MAIN_HAND).takeUnless { it.isEmpty } ?: getItemInHand(InteractionHand.OFF_HAND)
        }
    }

    /**
     * Modified version of [net.minecraft.world.item.BowItem.getPowerForTime]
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

    private val THROWABLES = mapOf(
        Items.SNOWBALL to EntityTypes.SNOWBALL,
        Items.EGG to EntityTypes.EGG,
        Items.BLUE_EGG to EntityTypes.EGG,
        Items.BROWN_EGG to EntityTypes.EGG,
        Items.ENDER_PEARL to EntityTypes.ENDER_PEARL,
        Items.EXPERIENCE_BOTTLE to EntityTypes.EXPERIENCE_BOTTLE
    )

    private fun mimicFor(entity: LivingEntity, stack: ItemStack, tickDelta: Float): TrajectoryMimic? {
        val item = stack.item
        if (item == Items.BOW || item == Items.TRIDENT) {
            if (!entity.isUsingItem) return null
            val isBow = item == Items.BOW
            val power = if (isBow) {
                getPullProgress(stack.getUseDuration(entity) - entity.useItemRemainingTicks + tickDelta) * 3
            } else {
                2.5f
            }
            return ProjectileMimic(
                entity.level(),
                entity,
                if (isBow) EntityTypes.ARROW else EntityTypes.TRIDENT,
                if (isBow) 0.6 else 0.99,
                1.0
            ).also { it.setProperties(entity, entity.xRot, entity.yRot, power) }
        }
        val type = THROWABLES[item] ?: return null
        val (power, pitchOffset, gravity) = when (item) {
            Items.EXPERIENCE_BOTTLE -> Triple(0.7f, -20f, 0.06)
            else -> Triple(1.5f, 0f, 0.03)
        }
        return ThrowableMimic(entity.level(), entity, type, gravity, 1.0)
            .also { it.setProperties(entity.xRot, entity.yRot, pitchOffset, power) }
    }

    @EventHandler
    var worldListener = Listener(
        EventHook<RenderEvent.World> { event ->
            val argb = lineColour.asARGB()
            mc.level?.entitiesForRendering()
                ?.filterIsInstance<LivingEntity>()
                ?.forEach {
                    val stack = it.getHeldItem() ?: return@forEach
                    val mimic = mimicFor(it, stack, event.tickDelta) ?: return@forEach

                    var offset = if (it == mc.player) {
                        Vec3(-0.1, 0.075, 0.0)
                            .xRot((-Math.toRadians(it.xRot.toDouble())).toFloat())
                            .yRot((-Math.toRadians(it.yRot.toDouble())).toFloat())
                    } else {
                        Vec3.ZERO
                    }

                    var previous: Vec3? = null
                    var steps = 0
                    while (!mimic.landed && steps++ < 1000) {
                        val point = Vec3(mimic.x + offset.x, mimic.y + offset.y, mimic.z + offset.z)
                        previous?.let { prev -> Gizmos.line(prev, point, argb) }
                        previous = point
                        mimic.tick()
                        offset *= 0.8
                    }

                    mimic.hit?.let { hit -> drawHitMarker(hit, mimic.face, mimic.diverged.coerceAtLeast(0.1)) }
                }
        }
    )

    /** Draws a circle of [radius] lying flat on [face] around [hit]. */
    private fun drawHitMarker(hit: Vec3, face: Direction?, radius: Double) {
        val normal = (face ?: Direction.UP).unitVec3
        // Two vectors spanning the plane of the face
        val u = if (face?.axis == Direction.Axis.Y) Vec3(1.0, 0.0, 0.0) else Vec3(0.0, 1.0, 0.0)
        val v = normal.cross(u)
        val centre = hit.add(normal.scale(0.01))
        val colour = Colour(0.4f, 1f, 1f, 1f).asARGB()
        val points = (0..24).map { i ->
            val angle = i / 24.0 * 2 * PI
            centre.add(u.scale(sin(angle) * radius)).add(v.scale(cos(angle) * radius))
        }
        points.zipWithNext { a, b -> Gizmos.line(a, b, colour, 2f) }
    }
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

        if (prevPitch == 0.0f && prevYaw == 0.0f) {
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

        val h = vec3d.horizontalDistance()
        yaw = (Mth.atan2(d, g) * 57.2957763671875).toFloat()
        pitch = (Mth.atan2(e, h) * 57.2957763671875).toFloat()

        dropPitchAndYaw()

        val slowdown = if (isInWater(boundingBox)) {
            drag
        } else {
            0.99
        }

        velocity = vec3d.scale(slowdown).subtract(0.0, 0.05000000074505806, 0.0)
        setPosition(x, y, z)
        landed = landed || y < 0
    }

    fun setProperties(
        user: Entity,
        pitch: Float,
        yaw: Float,
        speed: Float
    ) {
        val i = -Mth.sin(yaw * 0.017453292) * Mth.cos(pitch * 0.017453292)
        val j = -Mth.sin(pitch * 0.017453292)
        val k = Mth.cos(yaw * 0.017453292) * Mth.cos(pitch * 0.017453292)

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
        val vec3d = Vec3(x, y, z).normalize().scale(speed.toDouble())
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
        val vec3d = Vec3(x, y, z).normalize().scale(speed.toDouble())
        velocity = vec3d
        correctYawPitch(vec3d)
    }

    fun setProperties(
        pitch: Float,
        yaw: Float,
        pitchOffset: Float,
        power: Float
    ) {
        val i = -Mth.sin(yaw * 0.017453292) * Mth.cos(pitch * 0.017453292)
        val j = -Mth.sin((pitch + pitchOffset) * 0.017453292)
        val k = Mth.cos(yaw * 0.017453292) * Mth.cos(pitch * 0.017453292)
        this.setVelocity(i.toDouble(), j.toDouble(), k.toDouble(), power)
        divergence = power * _divergence
//        velocity = velocity.add(shooter.deltaMovement.x, if (shooter.onGround) 0.0 else shooter.deltaMovement.y, shooter.deltaMovement.z)
        velocity = velocity.add(0.0, if (shooter.onGround()) 0.0 else shooter.deltaMovement.y, 0.0)
    }

    override fun tick() {
        val box: AABB = boundingBox.expandTowards(velocity).inflate(1.0)
        val collisions =
            world.getEntities(null as Entity?, box) { entityx: Entity -> !entityx.isSpectator && entityx.isPickable() }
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
        val f = vec3d.horizontalDistance()
        yaw = (Mth.atan2(vec3d.x, vec3d.z) * 57.2957763671875).toFloat()
        pitch = (Mth.atan2(vec3d.y, f) * 57.2957763671875).toFloat()

        dropPitchAndYaw()

        val slowdown = if (isInWater(boundingBox)) {
            0.8
        } else {
            0.99
        }

        velocity = vec3d.scale(slowdown).subtract(0.0, gravity, 0.0)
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
                        val level = mc.level ?: continue
                        val fluidState: FluidState? = level.getFluidState(pooledMutable)
                        if (fluidState != null) {
                            if (fluidState.`is`(FluidTags.WATER)) {
                                val e = (q.toFloat() + fluidState.getHeight(level, pooledMutable)).toDouble()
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
        val f = vec3d.horizontalDistance()
        this.yaw = (Mth.atan2(vec3d.x, vec3d.z) * 57.2957763671875).toFloat()
        this.pitch = (Mth.atan2(vec3d.y, f) * 57.2957763671875).toFloat()
        this.prevYaw = this.yaw
        this.prevPitch = this.pitch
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
        val trace = world.clip(traceContext)

        if (trace.type != HitResult.Type.MISS) {
            face = trace.direction
            hit = trace.location
            this.landed = true
            return true
        }
        return false
    }
}
