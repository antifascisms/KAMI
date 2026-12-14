package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.TickEvent
import net.minecraft.client.gui.screens.inventory.ContainerScreen
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Inventory.isValidHotbarIndex
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.network.protocol.game.ServerboundPickItemPacket
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
@Module.Info(name = "AutoTotem", category = Module.Category.COMBAT)
object AutoTotem : Module() {
    @Setting(comment = "When enabled, AutoTotem will not replace your offhand if it's already carrying an item.")
    private var soft = false

    private val ItemStack.isTotem: Boolean
        get() = this.item === Items.TOTEM_OF_UNDYING

    @EventHandler
    val updateListener = Listener<TickEvent.InGame>({ event ->
        if (mc.screen is ContainerScreen) return@Listener
        val player = event.player

        val offHand = player.offhandItem
        // The player already has a totem in their offhand, so there is no reason to look for one.
        // Or, if soft mode is on, and the player has a stack in their offhand, quit.
        // Or, if the player is moving something around in their inventory, don't intervene.
        if (offHand.isTotem ||
            (!offHand.isEmpty && soft) ||
            !player.inventory.carried.isEmpty
        ) return@Listener

        player.inventory.items.forEach {
            if (it.isTotem) {
                val slot = player.inventory.findSlotMatchingItem(it)
                if (slot != -1) {
                    mc.connection?.let { net ->
                        // Swap totem server-side.
                        // This works by:
                        // If the totem in in the hotbar, sending a packet selecting the slot the totem is in.
                        // Or, if the totem was not in the hotbar, sending a block pick packet to swap the totem slot with the currently selected slot.
                        // Then, send a swap offhand and main hand packet.
                        // Lastly, revert swapped slots and revert to the last selected slot.
                        swapServerSide(player.inventory, slot, net)

                        // Awesome: everything is swapped server side, but it might actually take a while before the client knows!
                        // The server has to respond, and tell us that our inventory has changed.
                        // In this time, AutoTotem might've already ran on the next tick, spamming these packets over and over.
                        // To fix this, we also instantly modify it client-sided, and hope to God there are no desyncs.
                        swapClientSide(player.inventory, slot)

                        // No need to swap any more totems: we're done for the day
                        return@Listener
                    }
                }
            }
        }
    })

    private fun swapServerSide(
        inventory: Inventory,
        slot: Int,
        net: ClientPacketListener
    ) {
        val selectedSlot = inventory.slot
        val alreadySelected = selectedSlot == slot
        val slotIsInHotbar = isValidHotbarIndex(slot)

        if (!slotIsInHotbar) {
            // 'Pick block' the slot we want to retrieve.
            // It will go to the currently selected slot.
            net.sendPacket(ServerboundPickItemPacket(slot))
        } else if (!alreadySelected) {
            // Instantly change the selected slot to the one with the totem in it
            net.sendPacket(ServerboundSetCarriedItemPacket(slot))
        }

        // We now have a totem selected, so swap it with the offhand.
        net.sendPacket(
            ServerboundPlayerActionPacket(
                ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND,
                BlockPos.ZERO,
                Direction.DOWN
            )
        )

        if (!slotIsInHotbar) {
            // Swap the leftover back to its original slot
            net.sendPacket(ServerboundPickItemPacket(slot))
        }

        if (!alreadySelected) {
            // Move back to the real selected slot
            net.sendPacket(ServerboundSetCarriedItemPacket(selectedSlot))
        }
    }

    fun swapClientSide(inventory: Inventory, fromSlot: Int) {
        val offHandStack = inventory.offHand[0]
        inventory.offHand[0] = inventory.items[fromSlot]
        inventory.items[fromSlot] = offHandStack
    }
}
