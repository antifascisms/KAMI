package me.zeroeightsix.kami.feature.command

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import imgui.ImGui.alignTextToFramePadding
import imgui.ImGui.bullet
import imgui.ImGui.columns
import imgui.ImGui.nextColumn
import imgui.ImGui.separator
import imgui.ImGui.text
import imgui.ImGui.textColored
import imgui.ImGui.treeNodeEx
import imgui.ImGui.treePop
import imgui.ImGui.treePush
import imgui.flag.ImGuiCol
import imgui.flag.ImGuiTreeNodeFlags
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.KamiMod
import me.zeroeightsix.kami.event.TickEvent
import me.zeroeightsix.kami.feature.command.NbtCommand.open
import me.zeroeightsix.kami.gui.ImGuiScreen
import me.zeroeightsix.kami.gui.ImguiDSL.button
import me.zeroeightsix.kami.gui.ImguiDSL.child
import me.zeroeightsix.kami.gui.ImguiDSL.window
import me.zeroeightsix.kami.gui.ImguiDSL.windowContentRegionWidth
import me.zeroeightsix.kami.gui.ImguiDSL.withStyleColour
import me.zeroeightsix.kami.gui.KamiImgui
import me.zeroeightsix.kami.mc
import me.zeroeightsix.kami.util.text
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.NbtOps
import net.minecraft.util.ProblemReporter
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.storage.TagValueOutput
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.nbt.CollectionTag
import net.minecraft.nbt.NumericTag
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.world.phys.HitResult
import net.minecraft.core.BlockPos
object NbtCommand : Command() {
    var screen = NbtScreen(CompoundTag())
    var open = false

    private val FAILED_EXCEPTION =
        DynamicCommandExceptionType { Component.literal(it.toString()) }

    // this is required, as the chat closes all screens when a command is entered,
    // so the screen needs to be opened a tick later
    var opener: Listener<TickEvent.InGame>? = null

    init {
        opener = Listener({
            open = true
            mc.gui.setScreen(screen)
            KamiMod.EVENT_BUS.unsubscribe(opener)
        })
    }

    override fun register(dispatcher: CommandDispatcher<SharedSuggestionProvider>) {
        dispatcher register rootLiteral("nbt") {
            literal("look") {
                does {
                    val target = mc.hitResult
                    val tag = when (target?.type) {
                        HitResult.Type.BLOCK -> {
                            val entity = mc.level?.getBlockEntity((target as BlockHitResult).blockPos)
                            if (entity == null) {
                                throw FAILED_EXCEPTION.create("This Block is not a BlockEntity!")
                            } else entity.saveWithFullMetadata(registries())
                        }
                        HitResult.Type.ENTITY -> mc.crosshairPickEntity?.let(::saveEntity)
                        else -> {
                            throw FAILED_EXCEPTION.create("No Target found!")
                        }
                    }

                    open(tag ?: return@does 1)
                    0
                }
            }

            literal("self") {
                does {
                    open(mc.player?.let(::saveEntity) ?: return@does 1)
                    0
                }
            }

            literal("hand") {
                does {
                    val stack = mc.player?.mainHandItem
                    if (stack?.isEmpty == true) {
                        throw FAILED_EXCEPTION.create("You must hold an item!")
                    } else {
                        val tag = ItemStack.CODEC.encodeStart(registries().createSerializationContext(NbtOps.INSTANCE), stack)
                            .result().orElse(null)
                            ?: run { throw FAILED_EXCEPTION.create("The item you are holding could not be serialised!") }
                        open(tag)
                    }
                    0
                }
            }
        }
    }

    private fun registries(): HolderLookup.Provider = mc.level!!.registryAccess()

    private fun saveEntity(entity: Entity): CompoundTag {
        val output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries())
        entity.saveWithoutId(output)
        return output.buildResult()
    }

    private fun open(tag: Tag) {
        screen.tag = tag
        KamiMod.EVENT_BUS.subscribe(opener)
    }
}

class NbtScreen(
    var tag: Tag,
    private val defaultColor: Int = 0xFFFFFFFF.toInt()
) : ImGuiScreen(text(null, "Kami NBT")) {
    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, a)

        KamiImgui.frame(graphics) {
            this()
        }
    }

    operator fun invoke() {
        window("NBT", NbtCommand::open) {
            button("Copy", windowContentRegionWidth, 0f) {
                copyTagToClipboard(tag)
            }

            child("##nbtPane", border = true) {
                columns(2)
                showTree("NBT", tag)
                columns()
            }
        }
        if (!open) {
            this.onClose()
        }
    }

    private fun showTree(tagName: String, tag: Tag, appendix: Int = 0) {
        alignTextToFramePadding()
        var curApp = appendix
        if (treeNodeEx("$tagName##$curApp", ImGuiTreeNodeFlags.NoTreePushOnOpen)) {
            nextColumn()
            nextColumn()
            treePush("##")
            when (tag) {
                is CompoundTag -> {
                    for (key in tag.keySet())
                        tag[key]?.let {
                            if (tagIsDeep(it))
                                showTree(key, it, ++curApp)
                            else
                                withStyleColour(ImGuiCol.Text, tagColor(it)) {
                                    nbtLabelText(key, it.toString())
                                }
                        }
                }
                is CollectionTag -> {
                    for (t in tag)
                        if (tagIsDeep(t))
                            showTree("[array entry]", t, ++curApp)
                        else
                            withStyleColour(ImGuiCol.Text, tagColor(t)) {
                                nbtLabelText("[array entry]", t.toString())
                            }
                }
                else -> {
                    textColored(tagColor(tag), tag.toString())
                    separator()
                }
            }
            treePop()
        }
        nextColumn()
        nextColumn()
    }

    private fun tagIsDeep(tag: Tag): Boolean {
        val test = { t: Tag -> t is CompoundTag || t is ListTag }
        return when (tag) {
            is CompoundTag -> tag.size() > 1 || tag.keySet().map { tag[it]!! }.any(test)
            is CollectionTag -> tag.size() > 1 || tag.any(test)
            else -> false
        }
    }

    private fun copyTagToClipboard(tag: Tag) {
        mc.keyboardHandler.clipboard = tag.toString()
    }

    private fun tagColor(tag: Tag) = when (tag) {
        is NumericTag -> 0xFFFF00FF.toInt()
        is StringTag -> 0x00FF00FF.toInt()
        else -> defaultColor
    }

    private fun nbtLabelText(k: String, v: String) {
        bullet()
        text(k)
        nextColumn()
        text(v)
        nextColumn()
        separator()
    }
}
