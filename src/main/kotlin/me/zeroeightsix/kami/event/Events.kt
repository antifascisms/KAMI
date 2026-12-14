@file:Suppress("UNUSED_PARAMETER", "unused")

package me.zeroeightsix.kami.event

import java.util.function.Predicate
import me.zeroeightsix.kami.mc
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.client.gui.components.LerpingBossEvent
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.Camera
import net.minecraft.client.renderer.LightTexture
import com.mojang.blaze3d.platform.Window
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.player.Player
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket
import net.minecraft.network.chat.Component
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import net.minecraft.core.Direction
import org.joml.Matrix4f
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.ChunkAccess

class AddCollisionBoxToListEvent(
    val block: Block,
    val state: BlockState,
    val world: Level,
    val pos: BlockPos,
    val entityBox: AABB,
    val collidingBoxes: MutableList<AABB>,
    val entity: Entity,
    val isBool: Boolean
) : KamiEvent()

class ApplyFogEvent : KamiEvent()

class BindEvent(val key: Int, val scancode: Int, val i: Int) : KamiEvent() {
    val pressed = i != 0
    val ingame = mc.screen == null
}

class CharTypedEvent(val char: Char) : KamiEvent()

class CameraHurtEvent(val tickDelta: Float) : KamiEvent()

class CanBeControlledEvent(val entity: Entity, var canBeSteered: Boolean?) : KamiEvent()

open class ChunkEvent private constructor(val chunk: ChunkAccess?) : KamiEvent() {
    class Load(chunk: ChunkAccess?, val packet: ClientboundLevelChunkWithLightPacket) : ChunkEvent(chunk)
    class Unload(chunk: ChunkAccess?) : ChunkEvent(chunk)
}

class ClipAtLedgeEvent(val player: Player, var clip: Boolean? = null) : KamiEvent()

class CloseScreenInPortalEvent(val screen: Screen?) : KamiEvent()

class DisplaySizeChangedEvent

open class EntityEvent(val entity: Entity) : KamiEvent() {
    class EntityCollision(
        entity: Entity,
        var x: Double,
        var y: Double,
        var z: Double
    ) : EntityEvent(entity)

    class UpdateHealth(entity: Entity, val health: Float) : EntityEvent(entity)
}

class EntityJoinWorldEvent(val id: Int, val entity: Entity) : KamiEvent()

class EntityVelocityMultiplierEvent(val entity: Entity?, var multiplier: Float) : KamiEvent()

class MoveEntityFluidEvent(val entity: Entity, var movement: Vec3) : KamiEvent()

open class PacketEvent(val packet: Packet<*>) : KamiEvent() {

    class Receive(packet: Packet<*>) : PacketEvent(packet)
    class Send(packet: Packet<*>) : PacketEvent(packet)
}

class PlayerAttackBlockEvent(val position: BlockPos, val facing: Direction)

class PlayerAttackEntityEvent(val entity: Entity) : KamiEvent()

class PlayerMoveEvent(val type: MoverType, val vec: Vec3) : KamiEvent()

open class RenderBossBarEvent : KamiEvent() {
    class GetIterator(var iterator: Iterator<LerpingBossEvent>) : RenderBossBarEvent()
    class GetText(val bossBar: LerpingBossEvent, var text: Component) : RenderBossBarEvent()
    class Spacing(var spacing: Int) : RenderBossBarEvent()
}

open class RenderEvent private constructor(private val stage: Stage) : KamiEvent() {
    enum class Stage {
        WORLD, SCREEN
    }

    class Level(
        val tickDelta: Float,
        val matrixStack: PoseStack,
        val projection: Matrix4f
    ) :
        RenderEvent(Stage.WORLD) {

        init {
            era = Era.POST
        }
    }
}

class RenderGuiEvent(
    val window: Window,
    val matrixStack: PoseStack
) : KamiEvent()

class RenderPlayerNametagEvent(val entity: AbstractClientPlayer) : KamiEvent()

class RenderWeatherEvent(
    val manager: LightTexture,
    val f: Float,
    val d: Double,
    val e: Double,
    val g: Double
) : KamiEvent()

open class ScreenEvent(var screen: Screen?) : KamiEvent() {

    class Displayed(screen: Screen?) : ScreenEvent(screen)
    class Closed(screen: Screen?) : ScreenEvent(screen)
}

class TargetEntityEvent(
    val entity: Entity,
    val vec3d: Vec3,
    val vec3d2: Vec3,
    val box: AABB,
    val predicate: Predicate<Entity>,
    val d: Double,
    var trace: EntityHitResult?
) : KamiEvent()

open class TickEvent private constructor() : KamiEvent() {
    /**
     * This exists because many listeners for TickEvents will perform player null checks.
     * This event is ensured to only fire when the player and world is not null.
     */
    class InGame(val player: LocalPlayer, val world: ClientLevel) : TickEvent()

    /**
     * @see InGame
     */
    class OutOfGame : TickEvent()
}

class CameraUpdateEvent(
    val camera: Camera,
    val area: BlockGetter?,
    val focusedEntity: Entity?,
    val thirdPerson: Boolean,
    val inverseView: Boolean,
    val tickDelta: Float
) : KamiEvent()

class UpdateLookEvent(
    val deltaX: Double,
    val deltaY: Double
) : KamiEvent()