package me.zeroeightsix.kami.feature.command

import com.mojang.brigadier.CommandDispatcher
import me.zeroeightsix.kami.feature.FullFeature
import me.zeroeightsix.kami.util.text
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.ChatFormatting
import net.minecraft.ChatFormatting.GOLD
import net.minecraft.ChatFormatting.YELLOW
object ToggleCommand : Command() {
    override fun register(dispatcher: CommandDispatcher<SharedSuggestionProvider>) {
        dispatcher register rootLiteral("toggle") {
            argument("feature", FeatureArgumentType.fullFeature()) {
                does { ctx ->
                    val f: FullFeature = "feature" from ctx
                    f.enabled = !f.enabled
                    ctx replyWith text(GOLD) {
                        +"Toggled feature "
                        +f.name(YELLOW)
                        +", now "
                        +(if (f.enabled) "ON" else "OFF")(if (f.enabled) ChatFormatting.GREEN else ChatFormatting.RED)
                    }
                    0
                }
            }
        }
    }
}
