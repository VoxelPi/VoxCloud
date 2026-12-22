package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxy
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServer
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

// The instance also uses this monitor for preparation, cleanup and deletion.
internal class ControllerInstanceProcess(
    private val instance: ControllerInstanceImpl,
    private val controllerId: String,
    private val transition: (InstanceLifecycleState) -> Unit,
) {
    private val logger = KotlinLogging.logger(instance.id.name)
    private var currentProcess: Process? = null
    private var outputReader: Thread? = null

    @Volatile
    private var outputLines = mutableListOf<String>()

    @Volatile
    var logOutput = false

    val alive: Boolean
        @Synchronized get() = currentProcess?.isAlive == true

    @Synchronized
    fun start() {
        // Make sure the process is not already running.
        currentProcess?.let {
            check(!it.isAlive) { "Instance is already running" }
            handleExit(it)
        }

        // Build the process.
        transition(InstanceLifecycleState.STARTING)
        val childProcess = try {
            buildProcess(instance, controllerId)
        } catch (failure: Exception) {
            transition(InstanceLifecycleState.STOPPED)
            throw failure
        }
        currentProcess = childProcess

        // Keep track of the process's output.
        val history = mutableListOf<String>()
        outputLines = history
        outputReader = thread(isDaemon = true, name = "instance-output-${instance.id.name}") {
            try {
                childProcess.inputStream.bufferedReader().useLines { lines ->
                    lines.forEach { line ->
                        synchronized(history) { history.add(line) }
                        if (logOutput) {
                            logger.info { line }
                        }
                    }
                }
            } catch (exception: IOException) {
                logger.warn(exception) { "Failed to read output of instance \"${instance.id.name}\"" }
            }
        }

        // Call callback when the process exits.
        childProcess.onExit().whenComplete { _, _ -> handleExit(childProcess) }
    }

    @Synchronized
    fun stop(force: Boolean = false) {
        val process = currentProcess ?: return
        if (process.isAlive) {
            transition(InstanceLifecycleState.STOPPING)
            if (!force) {
                try {
                    executeCommand(if (instance is ControllerProxy) "end" else "stop")
                } catch (exception: IOException) {
                    logger.warn(exception) { "Unable to send stop command" }
                }
            }
            if (force || !process.waitFor(5, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                check(process.waitFor(5, TimeUnit.SECONDS)) { "Instance did not terminate after forced shutdown" }
            }
        }
        handleExit(process)
    }

    @Synchronized
    fun executeCommand(command: String) {
        val process = checkNotNull(currentProcess) { "Instance is stopped" }
        process.outputStream.write("$command\n".toByteArray())
        process.outputStream.flush()
    }

    /** Combined stdout and stderr of the most recently launched process, including after exit. */
    fun outputHistory(): List<String> {
        val lines = outputLines
        return synchronized(lines) { lines.toList() }
    }

    @Synchronized
    private fun handleExit(process: Process) {
        if (currentProcess !== process || process.isAlive) {
            return
        }

        // Drain trailing lines without blocking shutdown indefinitely if a descendant holds the pipe open.
        try {
            outputReader?.join(1000)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }

        // Stop the process.
        outputReader = null
        currentProcess = null
        transition(InstanceLifecycleState.STOPPED)
        if (process.exitValue() != 0) {
            logger.warn { "Instance exited with value ${process.exitValue()}" }
        }
    }

    private fun buildProcess(instance: ControllerInstanceImpl, controllerId: String): Process {
        val processBuilder = ProcessBuilder(generateProcessCommand(instance)).apply {
            directory(instance.directory.toFile())

            // Build process environment.
            environment().putAll(processPlaceholders(instance.installedApplication!!.options.environment, instance))
            for (addon in instance.installedAddons) {
                environment().putAll(processPlaceholders(addon.options.environment, instance))
            }
            environment()["VOXCLOUD_INSTANCE_ID"] = instance.id.qualifier
            environment()["VOXCLOUD_CONTROLLER_ID"] = controllerId
        }
        return processBuilder.redirectErrorStream(true).start()
    }

    private fun generateProcessCommand(instance: ControllerInstanceImpl): List<String> {
        val applicationPath = instance.applicationPath()?.toAbsolutePath()?.normalize()
            ?: throw IllegalStateException("Instance has no installed application")

        val args = mutableListOf("java")
        val platform = instance.platform

        when (platform) {
            is InstancePlatform.Server.Paper -> {
                args.add("-Dcom.mojang.eula.agree=true")
            }
            is InstancePlatform.Server.Fabric -> {
                args.add("-Dcom.mojang.eula.agree=true")
            }
            is InstancePlatform.Proxy.Velocity -> {
                args.addAll(listOf("-Xms512M", "-Xmx512M", "-XX:+UseG1GC", "-XX:G1HeapRegionSize=4M", "-XX:+UnlockExperimentalVMOptions", "-XX:+ParallelRefProcEnabled", "-XX:+AlwaysPreTouch"))
            }
        }

        // Add jvm arguments from the application artifact.
        val jvmArguments = instance.installedApplication!!.options.jvmArguments
        args.addAll(jvmArguments)

        // Specify application
        args.add("-jar")
        args.add(applicationPath.toString())

        when (instance) {
            is ControllerServer -> {
                when (platform) {
                    is InstancePlatform.Server.Fabric -> {
                        args.add("--port")
                        args.add(instance.port.toString())
                        args.add("--nogui")
                    }
                    is InstancePlatform.Server.Paper -> {
                        args.add("-p")
                        args.add(instance.port.toString())
                        args.add("-o") // Disable online mode (handled by proxy)
                        args.add("false")
                        args.add("--nogui")
                    }
                    else -> {
                        error("Can't generate application arguments. Unsupported platform: $platform")
                    }
                }
            }
            is ControllerProxy -> {
                when (platform) {
                    is InstancePlatform.Proxy.Velocity -> {
                        args.add("-p")
                        args.add(instance.port.toString())
                        args.add("--ignore-config-servers")
                    }
                    else -> {
                        error("Can't generate application arguments. Unsupported platform: $platform")
                    }
                }
            }
        }

        return args
    }

    private fun processPlaceholders(input: String, instance: ControllerInstanceImpl): String {
        return input
            .replace("{PROXY_FORWARDING_SECRET}", instance.proxyForwardingSecret)
    }

    private fun <K> processPlaceholders(input: Map<K, String>, instance: ControllerInstanceImpl): Map<K, String> {
        return input.mapValues { processPlaceholders(it.value, instance) }
    }
}
