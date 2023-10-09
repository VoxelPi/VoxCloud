package net.voxelpi.voxcloud.cloud

import io.github.oshai.kotlinlogging.KotlinLogging
import net.minecrell.terminalconsole.SimpleTerminalConsole
import org.jline.reader.LineReader
import org.jline.reader.LineReaderBuilder
import kotlin.concurrent.thread
import kotlin.system.exitProcess

class VoxCloudConsole : SimpleTerminalConsole() {

    private val logger = KotlinLogging.logger {}

    override fun start() {
        thread(true, isDaemon = true, name="console") {
            super.start()
        }
    }

    override fun isRunning(): Boolean {
        return true
    }

    override fun runCommand(command: String) {
        logger.info { "Run command: \"$command\"" }
        if (command == "stop") {
            exitProcess(0)
        }
    }

    override fun shutdown() {
        logger.info { "Shutting down" }
        exitProcess(0)
    }

    override fun buildReader(builder: LineReaderBuilder): LineReader {
        return super.buildReader(builder.appName("VoxCloud"))
    }
}
