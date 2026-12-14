package me.zeroeightsix.kami.feature.command

import com.mojang.brigadier.CommandDispatcher
import me.zeroeightsix.kami.mc
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.world.phys.Vec3
object HClipCommand : Command() {
    override fun register(dispatcher: CommandDispatcher<SharedSuggestionProvider>) {
        dispatcher register rootLiteral("hclip") {
            float("distance") {
                does { ctx ->
                    mc.player?.let {
                        val direction = Vec3.directionFromRotation(0f, it.yRot)
                        val distance: Float = "distance" from ctx
                        it.setPos(
                            it.x + direction.x * distance,
                            it.y,
                            it.z + direction.z * distance
                        )
                    }
                    0
                }
            }
        }
    }
}
