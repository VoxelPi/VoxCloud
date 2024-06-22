package net.voxelpi.voxcloud.cloud.console

import io.github.oshai.kotlinlogging.KotlinLogging
import net.minecrell.terminalconsole.SimpleTerminalConsole
import net.minecrell.terminalconsole.TerminalConsoleAppender
import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.command.CloudCommandManager
import net.voxelpi.voxcloud.cloud.command.CloudCommandSender
import org.jline.reader.LineReader
import org.jline.reader.LineReaderBuilder
import org.jline.utils.InfoCmp
import kotlin.concurrent.thread

class CloudConsole(
    private val cloud: VoxCloud,
    private val commandManager: CloudCommandManager,
) : SimpleTerminalConsole(), CloudCommandSender {

    private val logger = KotlinLogging.logger {}

    override fun start() {
        thread(true, isDaemon = true, name = "console") {
            super.start()
        }
    }

    override fun shutdown() {
        cloud.stop()
    }

    override fun isRunning(): Boolean {
        return true
    }

    fun sendMessage(message: String) {
        logger.info { message }
    }

    fun clear() {
        val terminal = TerminalConsoleAppender.getTerminal()!!
        terminal.puts(InfoCmp.Capability.clear_screen)
        terminal.flush()
    }

    override fun runCommand(command: String) {
        logger.info { "Run command: \"$command\"" }
        if (command == "stop") {
            cloud.stop()
        }
    }

    override fun buildReader(builder: LineReaderBuilder): LineReader {
        builder.appName("VoxCloud")
        builder.completer(CloudConsoleCompleter(this, commandManager))
        return super.buildReader(builder)
    }
}
