package me.zeroeightsix.kami.feature.command

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.feature.command.Command.Companion.commandBuildContext
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.arguments.item.ItemInput
import net.minecraft.commands.arguments.item.ItemArgument
import net.minecraft.world.item.ItemStack
import net.minecraft.network.chat.Component
object GiveCommand : Command() {

    private val FAILED_EXCEPTION =
        DynamicCommandExceptionType { Component.literal(it.toString()) }

    override fun register(dispatcher: CommandDispatcher<SharedSuggestionProvider>) {
        dispatcher register rootLiteral("give") {
            argument("item", ItemArgument.item(commandBuildContext)) {
                does { ctx ->
                    give("item" from ctx, 1)
                    0
                }

                integer("count") {
                    does { ctx ->
                        give("item" from ctx, "count" from ctx)
                        0
                    }
                }
            }
        }
    }

    private fun give(itemArgument: ItemInput, count: Int) {
        val player = mc.player ?: return

        if (!player.isCreative) {
            throw FAILED_EXCEPTION.create("You must be in creative mode to use this command")
        }

        val stack: ItemStack = itemArgument.createItemStack(count)

        if (player.mainHandItem?.isEmpty == true) {
            mc.gameMode?.handleCreativeModeItemAdd(stack, 36 + player.inventory?.selectedSlot!!)
        } else {
            val emptySlot: Int? = player.inventory?.freeSlot

            if (emptySlot!! < 9) {
                mc.gameMode?.handleCreativeModeItemAdd(stack, 36 + emptySlot)
            } else {
                mc.gameMode?.handleCreativeModeItemAdd(stack, 36 + player.inventory?.selectedSlot!!)
            }
        }
    }
}
