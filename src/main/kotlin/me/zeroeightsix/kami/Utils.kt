package me.zeroeightsix.kami

import imgui.ImGui
import imgui.ImGui.popStyleVar
import imgui.ImGui.pushStyleVar
import imgui.flag.ImGuiStyleVar
import imgui.internal.ImGui.popItemFlag
import imgui.internal.ImGui.pushItemFlag
import imgui.internal.flag.ImGuiItemFlags
import io.github.fablabsmc.fablabs.api.fiber.v1.tree.ConfigBranch
import io.github.fablabsmc.fablabs.api.fiber.v1.tree.ConfigLeaf
import io.github.fablabsmc.fablabs.api.fiber.v1.tree.ConfigNode
import me.zeroeightsix.kami.util.Friends
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen
import net.minecraft.client.gui.screens.inventory.BookEditScreen
import net.minecraft.tags.TagKey
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen
import net.minecraft.client.gui.components.EditBox
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import java.util.Optional
import java.util.stream.Stream
import kotlin.reflect.KMutableProperty0

val mc: Minecraft = Minecraft.getInstance()

// / Quality of life and primitive extensions

fun <T> tryOrNull(block: () -> T): T? = try {
    block()
} catch (e: Exception) {
    null
}

val <T> Optional<T>.kotlin
    get() = if (this.isPresent) this.get() else null

/**
 * If `true`, compute a value. Else, return `null`.
 *
 * Use only where the return value is used & makes sense. This method isn't supposed to be a cool if statement.
 */
infix fun <T> Boolean.then(block: () -> T): T? {
    if (this) return block()
    return null
}

fun Boolean.conditionalWrap(before: () -> Unit, during: () -> Unit, after: () -> Unit) {
    if (this) before()
    during()
    if (this) after()
}

fun wrapDisabled(conditional: Boolean, during: () -> Unit) {
    conditional.conditionalWrap(
        {
            pushItemFlag(ImGuiItemFlags.Disabled, true)
            pushStyleVar(ImGuiStyleVar.Alpha, ImGui.getStyle().alpha * 0.5f)
        },
        during,
        {
            popItemFlag()
            popStyleVar()
        }
    )
}

fun String.splitFirst(char: Char): Pair<String, String> {
    val index = this.indexOf(char)
    return Pair(this.substring(0, index), this.substring(index + 1))
}

inline fun <T> KMutableProperty0<T>.tempSet(value: T, block: () -> Unit) {
    val old = get()
    set(value)
    block()
    set(old)
}

@ExperimentalUnsignedTypes
val Long.unsignedInt
    get() = toUInt().toInt()

private class UnreachableError : Error()

fun unreachable(): Nothing = throw UnreachableError()

fun Player.isFriend() = Friends.isFriend(this.gameProfile.name)

// / Collection/iterable utilities

fun <T> Iterator<T>.forEachRemainingIndexed(startAt: Int = 0, action: (Int, T) -> Unit) {
    var index = startAt
    while (hasNext()) {
        action(index, next())
        index++
    }
}

/**
 * Returns a resettable, infinitely cycling iterator over this iterable.
 * Please note this will throw an exception if the underlying collection is empty.
 */
fun <T> Iterable<T>.cyclingIterator(): CyclingIterator<T> = CyclingIterator(this)

class CyclingIterator<T>(private val iterable: Iterable<T>) : Iterator<T> {
    var internalIterator = iterable.iterator()

    override fun hasNext(): Boolean = true

    override fun next(): T {
        if (!internalIterator.hasNext()) reset()
        return internalIterator.next()
    }

    fun reset() {
        internalIterator = iterable.iterator()
    }
}

fun ConfigNode.flattenedStream(): Stream<ConfigLeaf<*>> {
    return when (this) {
        is ConfigBranch -> {
            items.stream().flatMap { it.flattenedStream() }
        }
        is ConfigLeaf<*> -> {
            Stream.of(this)
        }
        else -> Stream.empty()
    }
}

/**
 * Returns the sum of all values produced by [selector] function applied to each element in the collection.
 */
inline fun <T> Iterable<T>.sumByFloat(selector: (T) -> Float): Float {
    var sum = 0f
    for (element in this) {
        sum += selector(element)
    }
    return sum
}

// / Math

operator fun Vec3.times(factor: Double): Vec3 = scale(factor)

val Entity.prevPos: Vec3
    get() = Vec3(xo, yo, zo)

fun Entity.getInterpolatedPos(tickDelta: Float = mc.deltaTracker.getGameTimeDeltaPartialTick(false)): Vec3 =
    getPosition(tickDelta)

// / Minecraft

val Minecraft.frameTime: Float
    get() = deltaTracker.getGameTimeDeltaPartialTick(false)

/**
 * Whether or not this [GuiEventListener] is actively consuming keypresses.
 *
 * In effect, only `true` if `this` is a [EditBox] and [EditBox.canConsumeInput]
 */
val GuiEventListener.expectingInput: Boolean
    get() = this is EditBox && this.canConsumeInput()

/**
 * Whether or not this [Screen] is expecting input.
 *
 * This returns true if
 * * The screen is an sign editing screen, or,
 * * The screen is a book editing screen, or,
 * * The screen is the creative inventory screen, or,
 * * The focused element of this screen is expecting (captures) input
 */
val Screen.expectingInput: Boolean
    get() = this is AbstractSignEditScreen ||
        this is BookEditScreen ||
        this is CreativeModeInventoryScreen ||
        this.isInputCaptured ||
        this.focused?.expectingInput == true

data class Colour(val a: Float, val r: Float, val g: Float, val b: Float) {
    fun asInts() = intArrayOf((a * 255).toInt(), (r * 255).toInt(), (g * 255).toInt(), (b * 255).toInt())

    fun asFloatRGBA() = floatArrayOf(r, g, b, a)

    fun withAlpha(alpha: Float) = copy(a = alpha)

    fun asARGB(): Int {
        val integers = asInts()
        return (integers[0] shl 24) or (integers[1] shl 16) or (integers[2] shl 8) or integers[3]
    }

    companion object {
        fun fromARGB(argb: Int): Colour {
            val a = ((argb shr 24) and 0xFF) / 255f
            val r = ((argb shr 16) and 0xFF) / 255f
            val g = ((argb shr 8) and 0xFF) / 255f
            val b = (argb and 0xFF) / 255f
            return Colour(a, r, g, b)
        }

        fun fromFloatRGBA(rgba: FloatArray): Colour {
            return Colour(rgba[3], rgba[0], rgba[1], rgba[2])
        }

        val WHITE = Colour(1f, 1f, 1f, 1f)
        val TRANSPARENT = Colour(0f, 1f, 1f, 1f)
    }
}

fun VertexConsumer.vertex(vec: Vec3): VertexConsumer = this.addVertex(vec.x.toFloat(), vec.y.toFloat(), vec.z.toFloat())

fun VertexConsumer.colour(colour: Colour): VertexConsumer = this.setColor(colour.r, colour.g, colour.b, colour.a)

fun <K, V> MutableMap<K, V>.put(p: Pair<K, V>) {
    put(p.first, p.second)
}

fun String.replaceAll(chars: Iterable<Char>, replacement: String): String {
    var s = this
    for (c in chars) {
        s = s.replace("$c", replacement)
    }
    return s
}

/**
 * A predicate on item stacks. (Replaces vanilla's ItemPredicate, which since 1.20.5 needs registry access to build.)
 */
fun interface ItemMatcher {
    fun test(stack: ItemStack): Boolean
}

operator fun Iterable<ItemMatcher>.contains(i: ItemStack): Boolean {
    for (item in this) {
        if (item.test(i))
            return true
    }
    return false
}

operator fun Iterable<ItemMatcher>.contains(i: Item) = i.defaultInstance in this

fun itemMatcher(item: Item) = ItemMatcher { it.`is`(item) }
fun itemMatcher(tag: TagKey<Item>) = ItemMatcher { it.`is`(tag) }

// i dont condone python but this is really cool
operator fun String.times(factor: Int) = this.repeat(factor)

/**
 * Swings [hand] for an item/block interaction (placing, using), like vanilla does after a predicted interaction:
 * the swing is client-side only; the server infers it from the interaction packet.
 */
fun net.minecraft.world.entity.LivingEntity.swingHand(hand: net.minecraft.world.InteractionHand) {
    swing(hand, getItemInHand(hand).interactAnimation, false)
}

/**
 * Swings the main hand for an attack (hitting an entity or punching a block), exactly like vanilla's `startAttack`:
 * the arm swings and a [net.minecraft.network.protocol.game.ServerboundPunchPacket] is sent. Without the punch packet
 * the attack looks like it had no swing to the server (and to anticheats).
 */
fun net.minecraft.client.player.LocalPlayer.attackSwing() {
    swing(net.minecraft.world.InteractionHand.MAIN_HAND, mainHandItem.attackAnimation, false)
    connection.send(net.minecraft.network.protocol.game.ServerboundPunchPacket.INSTANCE)
}

/** Level of the enchantment identified by [key] on this stack, or 0. Works without registry access. */
fun net.minecraft.world.item.ItemStack.enchantmentLevel(
    key: net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment>
): Int {
    val enchants = get(net.minecraft.core.component.DataComponents.ENCHANTMENTS) ?: return 0
    return enchants.entrySet().firstOrNull { it.key.`is`(key) }?.intValue ?: 0
}

/**
 * Draws [text] at a fractional position, like the old `Font.draw`/`drawShadow`.
 * Colours without alpha are treated as opaque, as the old font renderer did.
 *
 * @return the x coordinate right after the drawn text
 */
fun net.minecraft.client.gui.GuiGraphicsExtractor.drawText(text: String, x: Float, y: Float, colour: Int, shadow: Boolean): Float {
    val argb = if (colour and -0x4000000 == 0) colour or -0x1000000 else colour
    pose().pushMatrix()
    pose().translate(x, y)
    text(mc.font, text, 0, 0, argb, shadow)
    pose().popMatrix()
    return x + mc.font.width(text) + if (shadow) 1 else 0
}
