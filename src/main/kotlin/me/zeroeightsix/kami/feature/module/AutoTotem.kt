package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.TickEvent
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

@Module.Info(name = "AutoTotem", category = Module.Category.COMBAT)
object AutoTotem : Module() {
    @Setting(comment = "When enabled, AutoTotem will not replace your offhand if it's already carrying an item.")
    private var soft = false

    /** Button index that swaps the clicked slot with the offhand in a SWAP container click. */
    private const val OFFHAND_BUTTON = 40

    private val ItemStack.isTotem: Boolean
        get() = this.item === Items.TOTEM_OF_UNDYING

    @EventHandler
    val updateListener = Listener<TickEvent.InGame>({ event ->
        val screen = mc.gui.screen()
        if (screen is AbstractContainerScreen<*> && screen !is InventoryScreen) return@Listener
        val player = event.player

        val offHand = player.offhandItem
        // The player already has a totem in their offhand, so there is no reason to look for one.
        // Or, if soft mode is on, and the player has a stack in their offhand, quit.
        // Or, if the player is moving something around in their inventory, don't intervene.
        if (offHand.isTotem ||
            (!offHand.isEmpty && soft) ||
            !player.inventoryMenu.carried.isEmpty
        ) return@Listener

        for (slot in 0 until 36) {
            if (!player.inventory.getItem(slot).isTotem) continue
            // Inventory menu slot ids: 9..35 main inventory, 36..44 hotbar
            val menuSlot = if (slot < 9) slot + 36 else slot
            // Swaps the totem with the offhand on both client and server in a single click.
            mc.gameMode?.handleContainerInput(
                player.inventoryMenu.containerId,
                menuSlot,
                OFFHAND_BUTTON,
                ContainerInput.SWAP,
                player
            )
            return@Listener
        }
    })
}
