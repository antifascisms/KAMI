package me.zeroeightsix.kami.util

import me.zeroeightsix.kami.unreachable
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.ChatFormatting
// Required to scope the TextComponent in the String.invoke extension function
class TextBuilder(string: String) : Component.literal(string) {
    /**
     * Creates a formatted [MutableComponent] from `this` String, but does not append it to this [TextBuilder]
     */
    operator fun String.invoke(
        formatting: ChatFormatting? = null,
        block: TextBuilder.() -> Unit = {}
    ): MutableComponent = TextBuilder(this).also {
        formatting?.let { f -> it.formatted = f }
    }.also(block)

    /**
     * Calls the invocation operator overload on this string with no parameters, and adds it to this [TextBuilder].
     */
    operator fun String.unaryPlus() = +this()

    /**
     * Adds `this` [MutableComponent] to the scoped [TextBuilder]
     */
    operator fun MutableComponent.unaryPlus(): MutableComponent = this@TextBuilder.append(this)

    var formatted: ChatFormatting
        get() = unreachable()
        set(value) {
            this.formatted(value)
        }
}

fun text(
    formatting: ChatFormatting? = null,
    root: String = "",
    block: TextBuilder.() -> Unit = {}
) = TextBuilder(root).also {
    formatting?.let { f -> it.formatted = f }
}.also(block)
