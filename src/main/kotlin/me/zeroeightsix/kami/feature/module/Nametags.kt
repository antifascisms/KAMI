package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.Colour
import me.zeroeightsix.kami.event.RenderGuiEvent
import me.zeroeightsix.kami.feature.module.Module.Category
import me.zeroeightsix.kami.feature.module.Module.Info
import me.zeroeightsix.kami.getInterpolatedPos
import me.zeroeightsix.kami.setting.GenerateType
import me.zeroeightsix.kami.target.EntityCategory
import me.zeroeightsix.kami.target.EntitySupplier
import me.zeroeightsix.kami.util.VectorMath
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.tags.EnchantmentTags
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.Enchantment
import org.joml.Vector4f
import kotlin.math.roundToInt

@Info(
    name = "Nametags",
    description = "Draws detailed nametags above entities",
    category = Category.RENDER
)
object Nametags : Module() {

    @Setting
    var targets = EntitySupplier(
        mapOf(
            EntityCategory.PASSIVE to NametagsTarget(false, colour = Colour(0.3f, 0.3f, 1f, 0.3f)),
            EntityCategory.HOSTILE to NametagsTarget(colour = Colour(0.75f, 1f, 0.3f, 0.3f)),
            EntityCategory.ALL_PLAYERS to NametagsTarget(
                distance = true,
                items = NametagsTarget.Items.JUST_ITEMS,
                colour = Colour(1f, 1f, 1f, 1f)
            )
        ),
        mapOf()
    )

    private fun equipment(entity: Entity): List<ItemStack> =
        (entity as? LivingEntity)?.let { living ->
            EquipmentSlot.entries.map { living.getItemBySlot(it) }.filterNot { it.isEmpty }
        } ?: emptyList()

    @EventHandler
    val hudRenderListener = Listener<RenderGuiEvent>({
        val graphics = it.graphics
        val font = mc.font
        // The 'reference width' for the health indicator
        // This is the width subtracted from the health bar's width instead of the actual health being rendered, for consistency
        // It is scaled down, so we divide by 2.
        val fHWidth = font.width("36") / 2f

        // Projected here rather than during world rendering so the camera is already up to date for this frame.
        val renderQueue = targets.targets.mapNotNull { (entity, properties) ->
            val interpolated = entity.getInterpolatedPos(it.tickDelta)
            VectorMath.project3Dto2D(
                interpolated.add(0.0, entity.getEyeHeight(entity.pose).toDouble() + 0.5, 0.0)
            )?.let { p -> Triple(entity, p, properties) }
        }

        renderQueue.forEach { (entity, pos, properties) ->
            val text = entity.displayName.string
            val width = font.width(text)
            val colour = properties.colour.asARGB()

            // We draw bottom-to-top to easily shift the y coordinate based on what does get rendered and what not.
            var y = pos.y - font.lineHeight

            if (properties.distance) {
                y -= font.lineHeight / 2f
                val distText = "${pos.w.roundToInt()}m"
                val distW = font.width(distText) / 4f
                graphics.scaled(pos.x - distW, y + font.lineHeight, 0.5f) {
                    graphics.text(font, distText, 0, 0, colour, true)
                }
            }

            if (properties.health && entity is LivingEntity) {
                // Shift everything else up by 2.5 pixels, which is the height of the health bar.
                y -= 2.5f
                drawHealthBar(graphics, width, pos, y + font.lineHeight, fHWidth, entity, properties.colour)
            }

            // Draw the nametag itself
            graphics.scaled(pos.x - width / 2f, y, 1f) {
                graphics.text(font, text, 0, 0, colour, true)
            }
            y -= font.lineHeight

            properties.items.renderer(graphics, pos, y, colour, entity)
        }
    })

    /** Runs [block] with the pose translated to ([x], [y]) and scaled by [scale]. */
    internal inline fun GuiGraphicsExtractor.scaled(x: Float, y: Float, scale: Float, block: () -> Unit) {
        pose().pushMatrix()
        try {
            pose().translate(x, y)
            if (scale != 1f) pose().scale(scale, scale)
            block()
        } finally {
            pose().popMatrix()
        }
    }

    private fun drawHealthBar(
        graphics: GuiGraphicsExtractor,
        width: Int,
        pos: Vector4f,
        y: Float,
        fHWidth: Float,
        entity: LivingEntity,
        colour: Colour
    ) {
        val x = pos.x - width / 2f
        val absorption = entity.absorptionAmount
        // We never want the bar width to be extremely small, so we limit it to being as big as the health text.
        val barWidth = (width.toFloat() - fHWidth).coerceAtLeast(fHWidth) - 1

        // Fills are drawn at 4x resolution so fractional widths and heights still look right.
        graphics.scaled(x, y, 0.25f) {
            fun fill(c: Colour, w: Float, h: Float = 2f) =
                graphics.fill(0, 0, (w * 4).roundToInt(), (h * 4).roundToInt(), c.asARGB())
            fill(Colour(colour.a * 0.5f, 0f, 0f, 0f), barWidth, 2.5f)
            fill(Colour(colour.a * 0.7f, 1f, 0f, 0f), barWidth * (entity.health / entity.maxHealth).coerceIn(0f, 1f))
            if (absorption > 0) {
                fill(Colour(colour.a * 0.7f, 1f, .85f, 0f), barWidth * (absorption / entity.maxHealth).coerceAtMost(1f))
            }
        }

        // To align the center baseline with the health bar
        val textY = -mc.font.lineHeight / 2f / 2f
        graphics.scaled(x + barWidth + 1, y + textY, 0.5f) {
            graphics.text(mc.font, "${(entity.health + absorption).roundToInt()}", 0, 0, colour.asARGB(), true)
        }
    }

    @GenerateType("Options")
    class NametagsTarget(
        var health: Boolean = true,
        var distance: Boolean = false,
        var items: Items = Items.NONE,
        var colour: Colour = Colour.WHITE
    ) {
        enum class Items(val renderer: (GuiGraphicsExtractor, Vector4f, Float, Int, Entity) -> Unit) {
            NONE({ _, _, _, _, _ -> }),
            JUST_ITEMS({ graphics, pos, y, _, entity ->
                val equipped = equipment(entity)
                val startX = pos.x - equipped.size * 16f * 0.5f
                graphics.scaled(startX, y - 16f + mc.font.lineHeight / 2f, 1f) {
                    equipped.forEachIndexed { i, stack ->
                        graphics.item(stack, i * 16, 0)
                        graphics.itemDecorations(mc.font, stack, i * 16, 0)
                    }
                }
            }),
            ITEMS_AND_ENCHANTS({ graphics, pos, y, colour, entity ->
                JUST_ITEMS.renderer(graphics, pos, y, colour, entity)
                val y = y - 16 // Items are 16 pixels in size, we're going to draw enchantments above them.
                val equipped = equipment(entity)

                graphics.scaled(pos.x - equipped.size * 16f * 0.5f, y, 0.5f) {
                    equipped.forEachIndexed { i, stack ->
                        var ty = 0
                        stack.get(DataComponents.ENCHANTMENTS)?.entrySet()?.forEach { entry ->
                            val name = shortName(entry.key)
                            val lvl = Component.translatable("enchantment.level.${entry.intValue}").withStyle(ChatFormatting.GRAY)
                            graphics.text(mc.font, name.copy().append(lvl), i * 32, ty, colour, true)
                            ty -= mc.font.lineHeight
                        }
                    }
                }
            });

            companion object {
                private val syllables = Regex("[aeiou]")
                private val shortNames = HashMap<Holder<Enchantment>, Component>()

                /** Three-letter abbreviation of an enchantment's name, red if it is a curse. */
                fun shortName(holder: Holder<Enchantment>): Component = shortNames.getOrPut(holder) {
                    val words = holder.value().description().string.split(" ")
                    val short = if (words.size == 3) {
                        "${words[0][0]}${words[1][0]}${words[2][0]}"
                    } else {
                        words.joinToString("") { it.replace(syllables, "") }.take(3)
                    }
                    Component.literal(short).let { text ->
                        if (holder.`is`(EnchantmentTags.CURSE)) text.withStyle(ChatFormatting.RED) else text
                    }
                }
            }
        }
    }
}
