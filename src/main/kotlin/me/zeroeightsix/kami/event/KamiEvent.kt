package me.zeroeightsix.kami.event

import me.zero.alpine.event.type.Cancellable
import me.zeroeightsix.kami.util.Wrapper
open class KamiEvent : Cancellable() {
    var era = Era.PRE
        protected set
    val partialTicks: Float = Wrapper.getMinecraft().deltaTracker.getGameTimeDeltaPartialTick(false)

    enum class Era {
        PRE, POST
    }
}
