package net.voxelpi.voxcloud.controller.console

import io.github.oshai.kotlinlogging.KotlinLogging
import io.papermc.pearl.console.ConsoleKeys
import io.papermc.pearl.console.PearlConsole
import io.papermc.pearl.console.log4j.ConsoleShutdown
import io.papermc.pearl.console.log4j.PearlConsoleAppender
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.logger.slf4j.ComponentLogger
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.controller.ControllerApplication
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CloudCommandSender
import org.incendo.cloud.exception.ArgumentParseException
import org.incendo.cloud.exception.InvalidSyntaxException
import org.incendo.cloud.exception.NoSuchCommandException
import org.jline.reader.LineReader
import org.jline.terminal.Terminal
import org.jline.utils.InfoCmp
import kotlin.concurrent.thread

class CloudConsole(
    private val controller: ControllerApplication,
    private val commandManager: CloudCommandManager,
) : CloudCommandSender {

    private val logger = KotlinLogging.logger {}
    private val componentLogger = ComponentLogger.logger()

    @Volatile
    private var console: PearlConsole? = null

    @Volatile
    private var terminal: Terminal? = null

    fun start() {
        if (console != null) {
            return
        }

        val console = createConsole()
        PearlConsoleAppender.attach(console)
        this.console = console

        // Start the console (blocking) on its own thread.
        thread(name = "console", isDaemon = true, block = console::run)
    }

    private fun createConsole(): PearlConsole {
        return PearlConsole.builder()
            .logger(componentLogger)
            .commands(this::processInput)
            .terminal { terminal ->
                terminal
                    .reader { builder ->
                        val reader = builder.apply {
                            appName("VoxCloud")
                            option(LineReader.Option.COMPLETE_IN_WORD, true)
                            option(LineReader.Option.DISABLE_EVENT_EXPANSION, true)
                            completer(CloudConsoleCompleter(this@CloudConsole, commandManager))
                            variable(LineReader.HISTORY_FILE, controller.workspace.dataDirectory.resolve("command_history.txt"))
                        }.build()

                        ConsoleKeys.bindKeypad(reader)
                        this@CloudConsole.terminal = reader.terminal
                        reader
                    }
                    .onInterrupt { line ->
                        if (line.isEmpty()) {
                            controller.stop()
                        }
                    }
                    .onEndOfFile(controller::stop)
            }
            .build()
    }

    fun printHeader() {
        sendMessage(" _____         _____ _           _ ")
        sendMessage("|  |  |___ _ _|     | |___ _ _ _| |   <color:#98C379>Version<gray>: <reset>${VoxCloudBuildParameters.VERSION}")
        sendMessage("|  |  | . |_'_|   --| | . | | | . |   <color:#98C379>Commit<gray>: <reset>${VoxCloudBuildParameters.GIT_COMMIT}")
        sendMessage(" \\___/|___|_,_|_____|_|___|___|___|   <color:#98C379>Branch<gray>: <reset>${VoxCloudBuildParameters.GIT_BRANCH}")
        sendMessage("")
    }

    /**
     * Erases the prompt before the controller logs shutdown messages.
     */
    fun stopping() {
        terminal = null
        console?.stopping()
        console = null
    }

    fun cleanup() {
        stopping()
        ConsoleShutdown.shutdown()
    }

    override fun sendMessage(message: Component) {
        componentLogger.info(message)
    }

    fun clear() {
        val terminal = terminal ?: return
        terminal.puts(InfoCmp.Capability.clear_screen)
        terminal.flush()
    }

    private fun processInput(input: String) {
        val command = input.trim()
        if (command.isNotEmpty()) {
            runCommand(command)
        }
    }

    private fun runCommand(command: String) {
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
}
