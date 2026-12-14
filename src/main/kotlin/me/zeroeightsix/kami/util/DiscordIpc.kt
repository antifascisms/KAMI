package me.zeroeightsix.kami.util

import com.google.gson.JsonObject
import java.io.Closeable
import java.io.File
import java.io.RandomAccessFile
import java.net.StandardProtocolFamily
import java.net.UnixDomainSocketAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.SocketChannel
import java.util.UUID
import java.util.concurrent.Executors

/**
 * Minimal Discord rich presence client speaking Discord's local IPC protocol directly
 * (unix domain socket on macOS/Linux, named pipe on Windows), so no native libraries are needed.
 *
 * All IO happens on a single daemon thread; failures (e.g. Discord not running) are silently ignored
 * and the connection is retried on the next update.
 */
class DiscordIpc(private val applicationId: String) {

    data class Activity(
        val details: String?,
        val state: String?,
        val largeImage: String? = null,
        val largeText: String? = null,
        val smallImage: String? = null,
        val smallText: String? = null,
        val startTimestamp: Long? = null
    )

    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "KAMI Discord IPC").apply { isDaemon = true }
    }
    private var pipe: Pipe? = null

    fun update(activity: Activity) = executor.execute {
        try {
            val pipe = pipe ?: connect() ?: return@execute
            pipe.write(OP_FRAME, setActivity(activity).toString())
            pipe.read() // consume the response so the pipe doesn't fill up
        } catch (e: Exception) {
            closePipe()
        }
    }

    fun shutdown() = executor.execute {
        try {
            pipe?.write(OP_FRAME, setActivity(null).toString())
        } catch (_: Exception) {
        }
        closePipe()
    }

    private fun setActivity(activity: Activity?) = JsonObject().apply {
        addProperty("cmd", "SET_ACTIVITY")
        addProperty("nonce", UUID.randomUUID().toString())
        add("args", JsonObject().apply {
            addProperty("pid", ProcessHandle.current().pid())
            if (activity != null) add("activity", JsonObject().apply {
                activity.details?.takeIf { it.isNotEmpty() }?.let { addProperty("details", it.take(128)) }
                activity.state?.takeIf { it.isNotEmpty() }?.let { addProperty("state", it.take(128)) }
                activity.startTimestamp?.let { start ->
                    add("timestamps", JsonObject().apply { addProperty("start", start) })
                }
                add("assets", JsonObject().apply {
                    activity.largeImage?.let { addProperty("large_image", it) }
                    activity.largeText?.let { addProperty("large_text", it) }
                    activity.smallImage?.let { addProperty("small_image", it) }
                    activity.smallText?.let { addProperty("small_text", it) }
                })
            })
        })
    }

    private fun connect(): Pipe? {
        for (i in 0..9) {
            val pipe = try {
                Pipe.open(i)
            } catch (e: Exception) {
                null
            } ?: continue
            try {
                pipe.write(OP_HANDSHAKE, JsonObject().apply {
                    addProperty("v", 1)
                    addProperty("client_id", applicationId)
                }.toString())
                val (op, _) = pipe.read()
                if (op == OP_FRAME) {
                    this.pipe = pipe
                    return pipe
                }
            } catch (_: Exception) {
            }
            pipe.close()
        }
        return null
    }

    private fun closePipe() {
        try {
            pipe?.close()
        } catch (_: Exception) {
        }
        pipe = null
    }

    private abstract class Pipe : Closeable {
        protected abstract fun writeBytes(buf: ByteBuffer)
        protected abstract fun readFully(buf: ByteBuffer)

        fun write(op: Int, json: String) {
            val data = json.toByteArray(Charsets.UTF_8)
            val buf = ByteBuffer.allocate(8 + data.size).order(ByteOrder.LITTLE_ENDIAN)
            buf.putInt(op).putInt(data.size).put(data).flip()
            writeBytes(buf)
        }

        fun read(): Pair<Int, String> {
            val header = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
            readFully(header)
            header.flip()
            val op = header.int
            val len = header.int
            require(len in 0..(1 shl 20)) { "Bad IPC frame length $len" }
            val body = ByteBuffer.allocate(len)
            readFully(body)
            return op to String(body.array(), Charsets.UTF_8)
        }

        companion object {
            fun open(index: Int): Pipe? {
                val name = "discord-ipc-$index"
                if (System.getProperty("os.name").lowercase().contains("win")) {
                    val file = File("\\\\?\\pipe\\$name")
                    return WindowsPipe(RandomAccessFile(file, "rw"))
                }
                val dirs = listOf("XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP")
                    .mapNotNull { System.getenv(it) }
                    .plus("/tmp")
                    .flatMap { listOf(it, "$it/app/com.discordapp.Discord", "$it/snap.discord") }
                for (dir in dirs) {
                    val path = File(dir, name).toPath()
                    if (!path.toFile().exists()) continue
                    val channel = SocketChannel.open(StandardProtocolFamily.UNIX)
                    try {
                        channel.connect(UnixDomainSocketAddress.of(path))
                        return UnixPipe(channel)
                    } catch (e: Exception) {
                        channel.close()
                    }
                }
                return null
            }
        }
    }

    private class UnixPipe(val channel: SocketChannel) : Pipe() {
        override fun writeBytes(buf: ByteBuffer) {
            while (buf.hasRemaining()) channel.write(buf)
        }

        override fun readFully(buf: ByteBuffer) {
            while (buf.hasRemaining()) if (channel.read(buf) < 0) throw java.io.EOFException()
        }

        override fun close() = channel.close()
    }

    private class WindowsPipe(val file: RandomAccessFile) : Pipe() {
        override fun writeBytes(buf: ByteBuffer) = file.write(buf.array(), buf.position(), buf.remaining())

        override fun readFully(buf: ByteBuffer) {
            file.readFully(buf.array(), buf.position(), buf.remaining())
            buf.position(buf.limit())
        }

        override fun close() = file.close()
    }

    companion object {
        private const val OP_HANDSHAKE = 0
        private const val OP_FRAME = 1
    }
}
