@file:Suppress("UNUSED_PARAMETER", "unused")

package me.zeroeightsix.kami.event

import me.zeroeightsix.kami.mc
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.client.gui.components.LerpingBossEvent
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.Camera
import com.mojang.blaze3d.platform.Window
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.player.Player
import net.minecraft.network.protocol.Packet
import net.minecraft.network.chat.Component
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import net.minecraft.core.Direction
import net.minecraft.world.phys.Vec3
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
    val ingame = mc.gui.screen() == null
}

class CharTypedEvent(val char: Char) : KamiEvent()

class CameraHurtEvent : KamiEvent()

class CanBeControlledEvent(val entity: Entity, var canBeSteered: Boolean?) : KamiEvent()

open class ChunkEvent private constructor(val chunk: ChunkAccess?) : KamiEvent() {
    class Load(chunk: ChunkAccess?) : ChunkEvent(chunk)
    class Unload(chunk: ChunkAccess?) : ChunkEvent(chunk)
}

/**
 * Chat messages sent by the player ([Send]) or added to the chat window ([Receive]).
 */
open class ChatMessageEvent private constructor() : KamiEvent() {
    /** @param isCommand whether this is a slash command (without the leading slash) */
    class Send(var message: String, val isCommand: Boolean) : ChatMessageEvent()
    class Receive(var message: Component) : ChatMessageEvent()
}

/**
 * Posted for every rendered entity; [colour] is the ARGB outline colour (0 for no outline).
 */
class EntityOutlineEvent(val entity: Entity, var colour: Int) : KamiEvent()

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

    /**
     * Posted once per frame while world gizmos can be submitted (see [net.minecraft.gizmos.Gizmos]).
     */
    class World(
        val tickDelta: Float
    ) :
        RenderEvent(Stage.WORLD) {

        init {
            era = Era.POST
        }
    }
}

class RenderGuiEvent(
    val window: Window,
    val graphics: GuiGraphicsExtractor,
    val tickDelta: Float
) : KamiEvent()

class RenderPlayerNametagEvent(val entity: AbstractClientPlayer) : KamiEvent()

class RenderWeatherEvent : KamiEvent()

open class ScreenEvent(var screen: Screen?) : KamiEvent() {

    class Displayed(screen: Screen?) : ScreenEvent(screen)
    class Closed(screen: Screen?) : ScreenEvent(screen)
}

class TargetEntityEvent(
    val entity: Entity,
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
    val tickDelta: Float
) : KamiEvent()

class UpdateLookEvent(
    val deltaX: Double,
    val deltaY: Double
) : KamiEvent()
