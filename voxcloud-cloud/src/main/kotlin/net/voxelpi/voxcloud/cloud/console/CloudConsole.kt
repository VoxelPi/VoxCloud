package net.voxelpi.voxcloud.cloud.console

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.logger.slf4j.ComponentLogger
import net.minecrell.terminalconsole.SimpleTerminalConsole
import net.minecrell.terminalconsole.TerminalConsoleAppender
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.command.CloudCommandManager
import net.voxelpi.voxcloud.cloud.command.CloudCommandSender
import org.incendo.cloud.exception.ArgumentParseException
import org.incendo.cloud.exception.InvalidSyntaxException
import org.incendo.cloud.exception.NoSuchCommandException
import org.jline.reader.LineReader
import org.jline.reader.LineReaderBuilder
import org.jline.utils.InfoCmp
import java.util.concurrent.CompletionException
import kotlin.concurrent.thread

class CloudConsole(
    private val cloud: VoxCloud,
    private val commandManager: CloudCommandManager,
) : SimpleTerminalConsole(), CloudCommandSender {

    private val logger = KotlinLogging.logger {}
    private val componentLogger = ComponentLogger.logger()

    override fun start() {
        thread(true, isDaemon = true, name = "console") {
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
        cloud.stop()
    }

    override fun isRunning(): Boolean {
        return true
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
        cloud.coroutineScope.launch {
            try {
                commandManager.commandExecutor().executeCommand(this@CloudConsole, command).await()
            } catch (exception: NoSuchCommandException) {
                logger.error { exception.message }
            } catch (outerException: CompletionException) {
                for (exception in outerException.suppressed) {
                    when (exception) {
                        is InvalidSyntaxException -> {
                            logger.error { exception.message }
                        }
                        is NoSuchCommandException -> {
                            logger.error { exception.message }
                        }
                        is ArgumentParseException -> {
                            logger.error { exception.cause.message }
                        }
                        else -> logger.error(exception) { exception.message }
                    }
                }
            } catch (exception: Exception) {
                logger.error(exception) { "An error occurred while running the last command." }
            }
        }
    }

    override fun buildReader(builder: LineReaderBuilder): LineReader {
        builder.appName("VoxCloud")
        builder.completer(CloudConsoleCompleter(this, commandManager))
        return super.buildReader(builder)
    }
}
