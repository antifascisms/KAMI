package me.zeroeightsix.kami.util

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument
import net.minecraft.core.BlockPos
import java.util.EnumMap
class InstrumentMap {
    private val instruments = EnumMap<NoteBlockInstrument, Array<BlockPos?>>(NoteBlockInstrument::class.java)

    operator fun get(instrument: NoteBlockInstrument): Array<BlockPos?> {
        return instruments.getOrPut(instrument) { arrayOfNulls(25) }
    }

    fun add(instrument: NoteBlockInstrument, note: Int, pos: BlockPos?) {
        this[instrument][note] = pos
    }
}
