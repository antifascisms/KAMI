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
    object ChatMessage {
        private val pattern = Pattern.compile("&[0123456789abcdefrlonmk]")
        operator fun invoke(text: String?): Component {
            val m = pattern.matcher(text ?: "")
            val sb = StringBuffer()
            while (m.find()) {
                m.appendReplacement(sb, "\u00A7" + m.group().substring(1))
            }
            m.appendTail(sb)
            return Component.literal(sb.toString())
        }
    }

    protected infix fun SharedSuggestionProvider.replyWith(with: MutableComponent) = (this as? KamiCommandSource)?.sendFeedback(with)
    protected infix fun <S : SharedSuggestionProvider> CommandContext<S>.replyWith(with: MutableComponent) = this.source replyWith with

    companion object {
        @JvmField
        var dispatcher = CommandDispatcher<SharedSuggestionProvider>()

        /** Registry context for argument types that need registry access (items, blocks). Built from vanilla data. */
        val commandBuildContext: net.minecraft.commands.CommandBuildContext by lazy {
            net.minecraft.commands.CommandBuildContext.simple(
                net.minecraft.core.HolderLookup.Provider.create(
                    net.minecraft.core.registries.BuiltInRegistries.REGISTRY.stream()
                        .map { it as net.minecraft.core.HolderLookup.RegistryLookup<*> }
                ),
                net.minecraft.world.flag.FeatureFlags.REGISTRY.allFlags()
            )
        }

        @JvmField
        var SECTION_SIGN = '\u00A7'

        @JvmStatic
        @Deprecated("")
        fun sendChatMessage(message: String) {
            sendRawChatMessage("&7[&a" + KamiMod.KAMI_KANJI + "&7] &r" + message)
        }

        @Deprecated("")
        fun sendRawChatMessage(message: String?) {
            mc.player?.sendSystemMessage(ChatMessage(message))
        }
    }
}
