package me.zeroeightsix.kami.feature.command

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listenable
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.KamiMod
import me.zeroeightsix.kami.event.TickEvent
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.util.ShulkerBoxCommon
import me.zeroeightsix.kami.util.text
import net.minecraft.ChatFormatting.RED
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.core.NonNullList
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.SimpleContainer
import net.minecraft.world.inventory.ShulkerBoxMenu
import net.minecraft.world.item.ItemStack

@Suppress("UNUSED")
object PeekCommand : Command(), Listenable {
    private var pending: Pair<SimpleContainer, Component>? = null

    private val FAILED_EXCEPTION =
        DynamicCommandExceptionType { Component.literal(it.toString()) }

    override fun register(dispatcher: CommandDispatcher<SharedSuggestionProvider>) {
        dispatcher register rootLiteral("peek") {
            does {
                val stack = mc.player?.mainHandItem
                if (stack != null && ShulkerBoxCommon.isShulkerBox(stack.item)) {
                    val contents = stack.get(DataComponents.CONTAINER)
                        ?: throw FAILED_EXCEPTION.create("Couldn't peek into shulker box. It might be empty.")
                    val items = NonNullList.withSize(27, ItemStack.EMPTY)
                    contents.copyInto(items)
                    pending = SimpleContainer(*items.toTypedArray()) to stack.hoverName
                    KamiMod.EVENT_BUS.subscribe(this@PeekCommand)
                } else {
                    throw FAILED_EXCEPTION.create("You must be holding a shulker box to peek into.")
                }
                0
            }
        }
    }

    @EventHandler
    var tickListener = Listener<TickEvent.InGame>({
        val player = it.player
        pending?.let { (container, name) ->
            try {
                val menu = ShulkerBoxMenu(-1, player.inventory, container)
                mc.gui.setScreen(ShulkerBoxScreen(menu, player.inventory, name))
            } catch (e: Exception) {
                player.sendOverlayMessage(text(RED, "Failed to read shulker box contents."))
            }
        }
        pending = null
        KamiMod.EVENT_BUS.unsubscribe(this)
    })
}
