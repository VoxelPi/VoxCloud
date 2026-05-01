package net.voxelpi.voxcloud.controller.console

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.logger.slf4j.ComponentLogger
import net.minecrell.terminalconsole.SimpleTerminalConsole
import net.minecrell.terminalconsole.TerminalConsoleAppender
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.controller.ControllerApplication
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CloudCommandSender
import org.incendo.cloud.exception.ArgumentParseException
import org.incendo.cloud.exception.InvalidSyntaxException
import org.incendo.cloud.exception.NoSuchCommandException
import org.jline.reader.LineReader
import org.jline.reader.LineReaderBuilder
import org.jline.utils.InfoCmp
import kotlin.concurrent.thread

class CloudConsole(
    private val controller: ControllerApplication,
    private val commandManager: CloudCommandManager,
) : SimpleTerminalConsole(), CloudCommandSender {

    private val logger = KotlinLogging.logger {}
    private val componentLogger = ComponentLogger.logger()
    private lateinit var reader: LineReader
    private var thread: Thread? = null
    private var running = false

    override fun start() {
        running = true
        this.thread = thread(true, isDaemon = true, name = "console") {
            super.start()
        }
    }

    fun printHeader() {
        sendMessage(" _____         _____ _           _ ")
        sendMessage("|  |  |___ _ _|     | |___ _ _ _| |   <color:#98C379>Version<gray>: <reset>${VoxCloudBuildParameters.VERSION}")
        sendMessage("|  |  | . |_'_|   --| | . | | | . |   <color:#98C379>Commit<gray>: <reset>${VoxCloudBuildParameters.GIT_COMMIT}")
        sendMessage(" \\___/|___|_,_|_____|_|___|___|___|   <color:#98C379>Branch<gray>: <reset>${VoxCloudBuildParameters.GIT_BRANCH}")
        sendMessage("")
    }

    override fun shutdown() {
        controller.stop()
    }

    fun cleanup() {
        if (this::reader.isInitialized) {
            reader.history.save()
        }
        running = false
        thread?.interrupt()
        thread?.join(1000)
    }

    override fun isRunning(): Boolean {
        return running
    }

    override fun sendMessage(message: Component) {
        componentLogger.info(message)
    }

    fun clear() {
        val terminal = TerminalConsoleAppender.getTerminal()!!
        terminal.puts(InfoCmp.Capability.clear_screen)
        terminal.flush()
    }

    override fun runCommand(command: String) {
        controller.coroutineScope.launch {
            try {
                commandManager.commandExecutor().executeCommand(this@CloudConsole, command).await()
            } catch (exception: NoSuchCommandException) {
                logger.error { exception.message }
            } catch (exception: InvalidSyntaxException) {
                logger.error { exception.message }
            } catch (exception: ArgumentParseException) {
                logger.error { exception.cause.message }
            } catch (exception: Exception) {
                logger.error(exception) { "An error occurred while running the last command." }
            }
        }
    }

    override fun buildReader(builder: LineReaderBuilder): LineReader {
        builder.appName("VoxCloud")
        builder.completer(CloudConsoleCompleter(this, commandManager))
        builder.variable(LineReader.HISTORY_FILE, controller.workspace.dataDirectory.resolve("command_history.txt"))
        builder.option(LineReader.Option.ERASE_LINE_ON_FINISH, true)
        this.reader = super.buildReader(builder)
        return reader
    }
}
