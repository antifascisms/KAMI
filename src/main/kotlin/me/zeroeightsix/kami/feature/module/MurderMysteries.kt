package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting.Constrain
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.TickEvent
import me.zeroeightsix.kami.util.text
import net.minecraft.world.item.Items
import net.minecraft.tags.ItemTags
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.ChatFormatting.AQUA
import net.minecraft.ChatFormatting.GOLD
import net.minecraft.ChatFormatting.RED
@Module.Info(
    name = "MurderMysteries",
    category = Module.Category.MISC,
    description = "Get notified when a player holds a dangerous item"
)
object MurderMysteries : Module() {

    @Setting
    private var innocuousItems = true

    @Setting
    private var weaponItems = true

    @Setting
    private var toolItems = true

    @Setting
    private var detectiveItems = false

    @Setting(comment = "Ignore wooden shovels from ToolItems")
    private var ignoreWoodenShovel = false

    @Setting(
        name = "CooldownOnOutput",
        comment = "How often it will say who is murderer"
    ) // This is how often it will tell the player in chat
    private var updateEvery: @Constrain.Range(min = 3.0, max = 16.0, step = 0.5) Float = 8f

    @Setting(comment = "Say who the murderer is in chat (WARNING: VERY EVIDENT YOU ARE USING THIS MODULE)")
    private var announceMode = false

    private var lastUpdate: Long = 0L

    private val innocentItemsList = listOf(
        Items.BLAZE_ROD,
        Items.BONE,
        Items.CARROT,
        Items.CARROT_ON_A_STICK,
        Items.COBWEB,
        Items.COD,
        Items.COOKED_COD,
        Items.COOKED_SALMON,
        Items.FEATHER,
        Items.GOLDEN_CARROT,
        Items.PRISMARINE_SHARD,
        Items.SALMON,
        Items.SPONGE,
        Items.STICK,
        Items.TROPICAL_FISH
    )
    private val detectiveItemsList = listOf(
        Items.ARROW,
        Items.BOW,
        Items.SNOWBALL
    )

    @EventHandler
    val worldListener = Listener<TickEvent.InGame>({
        val player = it.player
        if ((lastUpdate + (updateEvery * 1000f).toLong() <= System.currentTimeMillis()))
            mc.level?.players()?.forEach { otherPlayer ->
                // Make sure the player is not being told that they are the murderer
                if (otherPlayer == player) return@forEach

                // Check for weaponly items (swords, axes)s
                EquipmentSlot.entries.map { slot -> otherPlayer.getItemBySlot(slot) }.filterNot { s -> s.isEmpty }.forEach { itemStack ->
                    if ((weaponItems && (itemStack.`is`(ItemTags.AXES) || itemStack.`is`(ItemTags.SWORDS))) ||
                        (innocuousItems && (itemStack.item in innocentItemsList)) ||
                        (
                            toolItems && (
                                itemStack.`is`(ItemTags.SHOVELS) || itemStack.`is`(ItemTags.PICKAXES) ||
                                    itemStack.`is`(ItemTags.HOES) || itemStack.`is`(Items.SHEARS)
                                ) &&
                                !(itemStack.item == Items.WOODEN_SHOVEL && ignoreWoodenShovel)
                            )
                    ) {
                        lastUpdate = System.currentTimeMillis()
                        player.sendSystemMessage(
                            text {
                                +"[MurderMysteries] "
                                +otherPlayer.displayName.string(AQUA)
                                +" is the "
                                +"murderer"(RED)
                                +"! Wields "
                                +itemStack.hoverName.string(GOLD)
                                +"!"
                            }
                        )
                        if (announceMode) mc.connection?.sendChat("${otherPlayer.displayName.string} is the murderer! They have ${itemStack.hoverName.string}.")
                    }

                    // Check for items the detective or innocent players could use to stop them murderer
                    if (detectiveItems && itemStack.item in detectiveItemsList) {
                        lastUpdate = System.currentTimeMillis()
                        player.sendSystemMessage(
                            text {
                                +"[MurderMysteries] "
                                +otherPlayer.displayName.string(AQUA)
                                +" has "
                                +itemStack.hoverName.string(GOLD)
                                +"!"
                            }
                        )
                        if (announceMode) mc.connection?.sendChat("${otherPlayer.displayName.string} has ${itemStack.hoverName.string}!")
                    }
                }
            }
    })
}
