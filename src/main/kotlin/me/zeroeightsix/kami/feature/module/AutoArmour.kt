package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.TickEvent.InGame
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.core.component.DataComponents
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.item.ItemStack

@Module.Info(name = "AutoArmour", category = Module.Category.PLAYER)
object AutoArmour : Module() {

    @Setting
    var preferElytra = false

    /** Armour slots in the order of the old armour inventory: index 0 = feet .. 3 = head. */
    private val SLOTS = arrayOf(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD)

    private fun armourValue(stack: ItemStack, slot: EquipmentSlot): Int {
        if (stack.isEmpty) return 0
        if (preferElytra && slot == EquipmentSlot.CHEST && stack.has(DataComponents.GLIDER)) return Int.MAX_VALUE
        val modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS) ?: return 0
        val armour = modifiers.compute(Attributes.ARMOR, 0.0, slot)
        val toughness = modifiers.compute(Attributes.ARMOR_TOUGHNESS, 0.0, slot)
        // Weigh toughness slightly so it breaks ties between equal armour values
        return (armour * 100 + toughness * 10).toInt()
    }

    private fun slotOf(stack: ItemStack): EquipmentSlot? =
        stack.get(DataComponents.EQUIPPABLE)?.slot()?.takeIf { it.type == EquipmentSlot.Type.HUMANOID_ARMOR }

    @EventHandler
    private val updateListener = Listener<InGame>({
        val player = it.player
        if (player.tickCount % 2 == 0) return@Listener
        // If a container is opened, don't try to move around items.
        val screen = mc.gui.screen()
        if (screen is AbstractContainerScreen<*> && screen !is InventoryScreen) return@Listener

        // store slots and values of best armor pieces
        val bestArmorSlots = IntArray(4) { -1 }
        val bestArmorValues = IntArray(4) { i -> armourValue(player.getItemBySlot(SLOTS[i]), SLOTS[i]) }

        // search inventory for better armor
        for (slot in 0 until 36) {
            val stack = player.inventory.getItem(slot)
            if (stack.isEmpty || stack.count > 1) continue
            val equipSlot = slotOf(stack) ?: if (preferElytra && stack.has(DataComponents.GLIDER)) EquipmentSlot.CHEST else continue
            val armorType = SLOTS.indexOf(equipSlot)
            if (armorType == -1) continue
            val armorValue = armourValue(stack, equipSlot)
            if (armorValue > bestArmorValues[armorType]) {
                bestArmorSlots[armorType] = slot
                bestArmorValues[armorType] = armorValue
            }
        }

        // equip better armor
        for (armorType in 0 until 4) {
            var slot = bestArmorSlots[armorType]
            if (slot == -1) continue

            // check if armor can be swapped
            // needs 1 free slot where it can put the old armor
            val oldArmor = player.getItemBySlot(SLOTS[armorType])
            if (oldArmor.isEmpty || player.inventory.freeSlot != -1) {
                // hotbar fix
                if (slot < 9) slot += 36

                // swap armor
                if (!oldArmor.isEmpty) {
                    mc.gameMode!!.handleContainerInput(0, 8 - armorType, 0, ContainerInput.QUICK_MOVE, player)
                }
                mc.gameMode!!.handleContainerInput(0, slot, 0, ContainerInput.QUICK_MOVE, player)
                break
            }
        }
    })
}
