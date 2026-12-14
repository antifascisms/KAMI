package me.zeroeightsix.kami.feature.module

import io.github.fablabsmc.fablabs.api.fiber.v1.annotation.Setting
import me.zero.alpine.listener.EventHandler
import me.zero.alpine.listener.Listener
import me.zeroeightsix.kami.event.TickEvent
import me.zeroeightsix.kami.gui.text.CompiledText
import me.zeroeightsix.kami.util.DiscordIpc
import net.minecraft.util.Util.OS
import net.minecraft.util.Util.getPlatform
@Module.Info(name = "DiscordRPC", category = Module.Category.MISC, description = "Discord Rich presence")
object DiscordStatus : Module() {
    @Setting
    var firstLine = CompiledText(mutableListOf())

    @Setting
    var secondLine = CompiledText(mutableListOf())

    private const val updateLimit: Long = 15000L // 15 seconds, should be good. (prevents api rate limiting)
    private const val applicationId = "753664640789118999"
    private var lastUpdate: Long = 0L
    private val ipc by lazy { DiscordIpc(applicationId) }
    private var startTimestamp = 0L

    val messages = arrayOf(
        "kami red how???",
        "its really here",
        "bigrat.monster!!!",
        "free and open source ;)",
        "kami kami kami kami kami",
        "Scythe goddard mass gleaning",
        "i have a scoop!",
        "Not unfounded.",
        getOperatingSystemMessage(),
        "YES!!!!!!",
        "086 is NOT A PRIME NUMBER!",
        "3 is a PRIME NUMBER",
        "Also try our sister mod KAMI BLUE!",
        ":) (smiley face)",
        "Read rat ode by elizabeth acevedo"
    )

    override fun onEnable() {
        initDiscord()
    }

    override fun onDisable() {
        ipc.shutdown()
    }

    @EventHandler
    private val updateListener =
        Listener<TickEvent.InGame>({
            if ((lastUpdate + updateLimit <= System.currentTimeMillis())) {
                ipc.update(
                    DiscordIpc.Activity(
                        // Top half with modver and username
                        details = firstLine.toString(),
                        // Bottom half with server ip and funny message
                        state = secondLine.toString(),
                        largeImage = "kami", largeText = "kamiclient.com",
                        // TODO: Donator / contributor / whatever instead of big rat
                        smallImage = "bigrat", smallText = "he is massive :)",
                        startTimestamp = startTimestamp
                    )
                )
                lastUpdate = System.currentTimeMillis()
            }
        })

    fun initDiscord() {
        startTimestamp = System.currentTimeMillis() / 1000
        lastUpdate = System.currentTimeMillis() - updateLimit // Make it update instantly
    }

    private fun getOperatingSystemMessage() = when (getPlatform()) {
        OS.WINDOWS -> "win dow"
        OS.OSX -> "appl e"
        OS.LINUX -> "i use arch btw B)"
        else -> "wtf temple os how"
    }
}
