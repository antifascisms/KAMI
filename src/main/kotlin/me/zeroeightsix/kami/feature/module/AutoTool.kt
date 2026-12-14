package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.PlayerAttackBlockEvent
import me.zeroeightsix.kami.event.PlayerAttackEntityEvent
import me.zeroeightsix.kami.mixin.client.IClientPlayerInteractionManager
import me.zeroeightsix.kami.enchantmentLevel
import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.block.state.BlockState
@Module.Info(
    name = "AutoTool",
    description = "Automatically switch to the best tools when mining or attacking",
    category = Module.Category.MISC
)
object AutoTool : Module() {
    @Setting
    var preferredWeapon = PreferredWeapon.AXE

    @EventHandler
    private val leftClickListener =
        Listener(
            { event: PlayerAttackBlockEvent ->
                mc.level?.getBlockState(
                    event.position
                )?.let {
                    equipBestTool(
                        it,
                        event.position
                    )
                }
            }
        )

    @EventHandler
    private val attackListener =
        Listener(
            { _: PlayerAttackEntityEvent? -> equipBestWeapon() }
        )

    fun equipBestTool(blockState: BlockState, blockPos: BlockPos) {
        val player = mc.player ?: return
        val level = mc.level ?: return
        val previousSlot = player.inventory.selectedSlot
        var bestSlot = -1
        var max = 0f
        for (i in 0..8) {
            if (player.inventory.getItem(i).isEmpty) continue
            equip(i, updateServer = false)
            val delta = blockState.getDestroyProgress(player, level, blockPos)
            if (delta > max) {
                max = delta
                bestSlot = i
            }
        }
        if (bestSlot != -1)
            equip(bestSlot)
        else
            // if something went wrong, we will reset the selected slot to avoid desyncs
            equip(previousSlot, updateServer = false)
    }

    private val TOOL_TAGS = listOf(ItemTags.PICKAXES, ItemTags.SHOVELS, ItemTags.HOES)

    private fun attackDamage(stack: ItemStack): Double {
        val base = stack.get(DataComponents.ATTRIBUTE_MODIFIERS)?.compute(Attributes.ATTACK_DAMAGE, 0.0, EquipmentSlot.MAINHAND) ?: 0.0
        val sharpness = stack.enchantmentLevel(Enchantments.SHARPNESS)
        return base + if (sharpness > 0) 0.5 * sharpness + 0.5 else 0.0
    }

    fun equipBestWeapon() {
        val player = mc.player ?: return
        var bestSlot = -1
        var maxDamage = 0.0
        for (i in 0..8) {
            val stack = player.inventory.getItem(i)
            if (stack.isEmpty) continue
            val isPreferredWeapon = stack.`is`(preferredWeapon.tag)
            val isOtherTool = TOOL_TAGS.any { stack.`is`(it) } && PreferredWeapon.entries.none { stack.`is`(it.tag) }
            if (isPreferredWeapon || isOtherTool) {
                val damage = attackDamage(stack)
                if (damage > maxDamage) {
                    maxDamage = damage
                    bestSlot = i
                }
            }
        }
        if (bestSlot != -1) equip(bestSlot)
    }

    private fun equip(slot: Int, updateServer: Boolean = true) {
        mc.player?.inventory?.selectedSlot = slot
        if (updateServer)
            (mc.gameMode as IClientPlayerInteractionManager).invokeSyncSelectedSlot()
    }

    enum class PreferredWeapon(val tag: TagKey<Item>) {
        SWORD(ItemTags.SWORDS),
        AXE(ItemTags.AXES)
    }
}
