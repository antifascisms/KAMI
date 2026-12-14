package me.zeroeightsix.kami.feature.module

import me.zeroeightsix.kami.swingHand
import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import java.io.File
import java.io.IOException
import java.util.ArrayList
import java.util.TreeMap
import javax.sound.midi.InvalidMidiDataException
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.TickEvent
import me.zeroeightsix.kami.gui.ImguiDSL.button
import me.zeroeightsix.kami.mixin.extend.itemUseCooldown
import me.zeroeightsix.kami.setting.ImGuiExtra
import me.zeroeightsix.kami.times
import me.zeroeightsix.kami.util.InstrumentMap
import me.zeroeightsix.kami.util.MidiParser
import me.zeroeightsix.kami.util.Note
import me.zeroeightsix.kami.util.Viewblock.getIrreplaceableNeighbour
import me.zeroeightsix.kami.util.plus
import me.zeroeightsix.kami.util.text
import me.zeroeightsix.kami.wrapDisabled
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.NoteBlock.INSTRUMENT
import net.minecraft.world.level.block.NoteBlock.NOTE
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket
import net.minecraft.ChatFormatting
import net.minecraft.world.InteractionHand
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level
@Module.Info(
    name = "Notebot",
    category = Module.Category.MISC,
    description = "Plays music with noteblocks; put songs as .mid files in .minecraft/songs"
)
object Notebot : Module() {

    private var firstNote: Long = 0L
    private var elapsed: Long = 0L
    private var duration: Long = 0L
    private var playingSong = false

    private var noteSequence: TreeMap<Long, ArrayList<Note>> = TreeMap()
    private var instrumentMap = InstrumentMap()

    private var channelMap: TreeMap<Int, NoteBlockInstrument> = TreeMap()

    /* This is a bad way to have channels. In the future, I would like for there to be some way to display a map. */
    @Setting(name = "Channel 0")
    var channelZero = NoteBlockInstrument.HAT

    @Setting(name = "Channel 1")
    var channelOne = NoteBlockInstrument.HAT

    @Setting(name = "Channel 2")
    var channelTwo = NoteBlockInstrument.HAT

    @Setting(name = "Channel 3")
    var channelThree = NoteBlockInstrument.HAT

    @Setting(name = "Channel 4")
    var channelFour = NoteBlockInstrument.HAT

    @Setting
    var hatAlwaysAsFSharp = true

    @Setting(comment = "Name of MIDI file in the songs folder of your .minecraft directory")
    @ImGuiExtra.Post("renderButtons")
    var songName = "song_name.mid"

    @Suppress("unused")
    fun renderButtons() {
        button("Discover") { discoverSong() }
        button("Load") { loadSong() }
        playButton()
        pauseButton()
    }

    private fun playButton() {
        wrapDisabled(playingSong) {
            button("Play") {
                firstNote = System.currentTimeMillis() - elapsed
                playingSong = true
            }
        }
    }

    private fun pauseButton() {
        wrapDisabled(!playingSong) {
            button("Pause") {
                playingSong = false
            }
        }
    }

    private fun discoverSong() {
        val player = mc.player ?: return
        for (x in -4..4) {
            for (y in -4..4) {
                for (z in -4..4) {
                    val pos = player.position()?.plus(Vec3(x.toDouble(), y.toDouble(), z.toDouble())) ?: break
                    if (player.world.getBlockState(BlockPos(pos))?.block == Blocks.NOTE_BLOCK) {
                        val noteBlock = player.world.getBlockState(BlockPos(pos))
                        instrumentMap.add(noteBlock.get(INSTRUMENT), noteBlock.get(NOTE), BlockPos(pos))
                    }
                }
            }
        }
    }

    private fun loadSong() {
        mc.player?.let {
            playingSong = false
            val path = "songs${File.separator}$songName"
            try {
                duration = 0
                MidiParser.parse(path).let { parsed ->
                    noteSequence = parsed.first
                    channelMap = parsed.second
                    duration = parsed.first.lastKey()
                }
                displayActionbar(it, "Loaded song $path")
                elapsed = 0
            } catch (e: IOException) {
                displayActionbar(it, "Sound not found $path")
            } catch (e: InvalidMidiDataException) {
                displayActionbar(it, "Invalid MIDI Data: $path")
            }
        }
    }

    @EventHandler
    val listener = Listener<TickEvent.InGame>({
        if (playingSong) {
            val player = it.player
            if (!player.isCreative) {
                while (noteSequence.isNotEmpty() && noteSequence.firstKey() <= elapsed) {
                    playNotes(noteSequence.pollFirstEntry().value, player, it.world)
                }
                if (noteSequence.isEmpty()) {
                    displayActionbar(player, "Finished playing song.")
                    playingSong = false
                }
                elapsed = System.currentTimeMillis() - firstNote
                updateSongProgress(player, elapsed, duration)
            } else {
                // Pause song
                playingSong = false
                displayActionbar(player, "You are in creative mode and cannot play music.")
            }
        }
    })

    private fun playNotes(notes: List<Note>, player: LocalPlayer, world: Level) {
        val blockPosArr = mutableListOf<BlockPos?>()
        notes.forEach { n ->
            val channelsArray: Array<NoteBlockInstrument> =
                arrayOf(channelZero, channelOne, channelTwo, channelThree, channelFour)
            val number = n.track % (channelsArray.size - 1)
            val instrument = channelsArray[if (number < 0) 0 else number]
            blockPosArr.add(instrumentMap[instrument][if (instrument == NoteBlockInstrument.HAT && hatAlwaysAsFSharp) 0 else n.notebotNote])
        }
        playBlocks(blockPosArr, player, world)
    }

    private fun playBlocks(blockPosTracks: List<BlockPos?>, player: LocalPlayer, world: Level) {
        blockPosTracks.asSequence().filterNotNull().forEach { blockPos ->
            getIrreplaceableNeighbour(world, blockPos)?.let { (_, direction) ->
                if (player.position().closerThan(Vec3(blockPos.x.toDouble(), blockPos.y.toDouble(), blockPos.z.toDouble()), 6.0)) {
                    mc.connection?.let {
                        it.send(ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, blockPos, direction))
                        it.send(ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, blockPos, direction))
                    }
                    player.swingHand(InteractionHand.MAIN_HAND)
                    mc.itemUseCooldown = 4
                } else {
                    // Pause song
                    playingSong = false
                    displayActionbar(player, "You are not in range to play this block. Coordinates: [${blockPos.x}, ${blockPos.y}, ${blockPos.z}]")
                }
            }
        }
    }

    private fun updateSongProgress(player: LocalPlayer, elapsed: Long, duration: Long) {
        if (!playingSong) return
        val songbarLength = 32
        val elapsedSection = if (duration < 1) songbarLength - 1 else elapsed.toInt() / (duration.toInt() / songbarLength).coerceAtLeast(1)
        val unplayedSection = (songbarLength - (elapsedSection + 1)).coerceAtLeast(0)
        player.sendMessage(
            text {
                +"$songName: ${elapsed / 1000}s "
                +("-" * elapsedSection)(ChatFormatting.RED)
                +"o"(ChatFormatting.WHITE)
                +("-" * unplayedSection)(ChatFormatting.WHITE)
                +" ${duration / 1000}s"
            },
            true
        )
    }

    private fun displayActionbar(player: LocalPlayer, t: String) {
        player.displayClientMessage(text { +t }, true)
    }
}
