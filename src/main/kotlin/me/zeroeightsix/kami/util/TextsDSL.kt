package me.zeroeightsix.kami.util

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

/**
 * Scope for building a [MutableComponent]. MutableComponent is final in modern versions, so this wraps one.
 */
class TextBuilder(val component: MutableComponent) {
    /**
     * Creates a formatted [MutableComponent] from `this` String, but does not append it to this [TextBuilder]
     */
    operator fun String.invoke(
        formatting: ChatFormatting? = null,
        block: TextBuilder.() -> Unit = {}
    ): MutableComponent = TextBuilder(Component.literal(this)).also {
        formatting?.let { f -> it.component.withStyle(f) }
    }.also(block).component

    /**
     * Calls the invocation operator overload on this string with no parameters, and adds it to this [TextBuilder].
     */
    operator fun String.unaryPlus() = +this()

    /**
     * Adds `this` [MutableComponent] to the scoped [TextBuilder]
     */
    operator fun MutableComponent.unaryPlus(): MutableComponent = this@TextBuilder.component.append(this)
}

fun text(
    formatting: ChatFormatting? = null,
    root: String = "",
    block: TextBuilder.() -> Unit = {}
): MutableComponent = TextBuilder(Component.literal(root)).also {
    formatting?.let { f -> it.component.withStyle(f) }
}.also(block).component
