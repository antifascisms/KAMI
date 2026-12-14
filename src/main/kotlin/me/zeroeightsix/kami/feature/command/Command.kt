package me.zeroeightsix.kami.feature.command

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.context.CommandContext
import me.zeroeightsix.kami.KamiMod
import me.zeroeightsix.kami.feature.Feature
import me.zeroeightsix.kami.feature.FindFeature
import me.zeroeightsix.kami.mc
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import java.util.regex.Pattern
@FindFeature(findDescendants = true)
abstract class Command : Feature {

    override var hidden: Boolean = true
    override var name: String = javaClass.simpleName

    abstract fun register(dispatcher: CommandDispatcher<SharedSuggestionProvider>)

    @Deprecated("")
    class ChatMessage(text: String?) : Component.literal(text) {
        var text: String
        override fun copy(): TextComponent? {
            return ChatMessage(text)
        }

        init {
            val p = Pattern.compile("&[0123456789abcdefrlonmk]")
            val m = p.matcher(text)
            val sb = StringBuffer()
            while (m.find()) {
                val replacement = "\u00A7" + m.group().substring(1)
                m.appendReplacement(sb, replacement)
            }
            m.appendTail(sb)
            this.text = sb.toString()
        }
    }

    protected infix fun SharedSuggestionProvider.replyWith(with: MutableComponent) = (this as? KamiCommandSource)?.sendFeedback(with)
    protected infix fun <S : SharedSuggestionProvider> CommandContext<S>.replyWith(with: MutableComponent) = this.source replyWith with

    companion object {
        @JvmField
        var dispatcher = CommandDispatcher<SharedSuggestionProvider>()

        @JvmField
        var SECTION_SIGN = '\u00A7'

        @JvmStatic
        @Deprecated("")
        fun sendChatMessage(message: String) {
            sendRawChatMessage("&7[&a" + KamiMod.KAMI_KANJI + "&7] &r" + message)
        }

        @Deprecated("")
        fun sendRawChatMessage(message: String?) {
            mc.player?.sendMessage(ChatMessage(message), false)
        }
    }
}
