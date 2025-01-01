package net.voxelpi.voxcloud.controller.instance

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceLifecycleState
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyPlatform
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerPlatform
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

class ControllerInstanceProcess(
    val serviceService: ControllerInstanceService,
    val service: ControllerInstance,
) {

    /**
     * The process handle.
     */
    private var process: Process? = null

    /**
     * The logger.
     */
    private val logger = KotlinLogging.logger(service.serviceId.name)

    private val outputLines: MutableList<String> = mutableListOf()

    private var thread: Thread? = null

    public val alive: Boolean
        get() = process?.isAlive == true

    var logOutput: Boolean = false

    private fun generateCommand(): List<String> {
        val args = mutableListOf("java")
        val platform = service.platform

        when (platform) {
            is ControllerServerPlatform.Paper -> {
                args.add("-Dcom.mojang.eula.agree=true")
            }
            is ControllerProxyPlatform.Velocity -> {
                args.addAll(listOf("-Xms512M", "-Xmx512M", "-XX:+UseG1GC", "-XX:G1HeapRegionSize=4M", "-XX:+UnlockExperimentalVMOptions", "-XX:+ParallelRefProcEnabled", "-XX:+AlwaysPreTouch"))
            }
            else -> {
                logger.warn { "Can't generate jvm arguments. Unsupported platform: $platform" }
            }
        }

        // Specify application
        args.add("-jar")
        args.add(service.applicationPath().toAbsolutePath().normalize().toString())

        when (platform) {
            is ControllerServerPlatform.Paper -> {
                args.add("-p")
                args.add(service.port.toString())
                args.add("-o") // Disable online mode (handled by proxy)
                args.add("false")
                args.add("--nogui")
            }
            is ControllerProxyPlatform.Velocity -> {
                args.add("-p")
                args.add(service.port.toString())
                args.add("--ignore-config-servers")
            }
            else -> {
                logger.warn { "Can't generate application arguments. Unsupported platform: $platform" }
            }
        }

        return args
    }

    fun start() {
        if (alive) {
            return
        }

        outputLines.clear()

        val environmentVariables: Map<String, String> = mapOf(
            "voxcloud_service_qualifier" to service.serviceId.qualifier.toString(),
        )
        val command = generateCommand()

        val processBuilder = ProcessBuilder(command).apply {
            directory(service.directory.toFile())
            environment().putAll(environmentVariables)
            redirectErrorStream(true) // Errors should be redirected to process output.
        }

        // Start the process
        try {
            process = processBuilder.start().apply {
                onExit().whenComplete { result, exception ->
                    onExit(result, exception)
                }
            }
            serviceService.updateServiceLifecycle(service.serviceId, CloudInstanceLifecycleState.STARTING)
        } catch (exception: Exception) {
            logger.error(exception) { "Unable to start the process of service ${service.serviceId}" }
        }

        // Read the thread log
        thread = thread(start = true, isDaemon = true) {
            val reader = process!!.inputStream.bufferedReader(Charsets.UTF_8)
            reader.useLines { line ->
                line.forEach { line ->
                    outputLines.add(line)
                    if (logOutput) {
                        logger.info { line }
                    }
                }
            }
        }
    }

    fun stop() {
        // Check that process is already created.
        val process = process ?: return
        if (!process.isAlive) {
            return
        }

        // Run the stop command of the service.
        when (service) {
            is CloudServer -> executeCommand("stop")
            is CloudProxy -> executeCommand("end")
        }

        // Try stopping the service.
        try {
            // Wait for process to exit. Exit is handled by onExit handler.
            if (process.waitFor(5, TimeUnit.SECONDS)) {
                return
            }
        } catch (_: IllegalThreadStateException) {
        } catch (_: InterruptedException) {
        }

        // Stop the service by force.
        forceStop()
    }

    private fun onExit(process: Process, exception: Throwable?) {
        serviceService.updateServiceLifecycle(service.serviceId, CloudInstanceLifecycleState.STOPPED)
        if (exception != null) {
            logger.warn(exception) { "Process of service ${service.serviceId} exited with exception $exception." }
        }

        // Check the return value of the service process.
        val exitValue = process.exitValue()
        if (exitValue != 0) {
            logger.warn { "Process of service ${service.serviceId} exited with value $exitValue." }
        }

        // Wait for log thread to exit.
        thread?.join(1000)
        if (thread?.isAlive == true) {
            thread?.interrupt()
        }

        // Reset the process
        this.process = null
        this.thread = null
    }

    fun sendCommand(command: String) {
        process?.outputStream?.bufferedWriter(Charsets.UTF_8)?.use {
            it.write(command)
        }
    }

    fun forceStop() {
        process?.destroyForcibly()
        process = null
    }

    fun alive(): Boolean {
        return process?.isAlive == true
    }

    fun output(): List<String> {
        return outputLines
    }

    fun executeCommand(command: String) {
        // Check that process is already created.
        val process = process ?: return

        try {
            process.outputStream.write("$command\n".toByteArray())
            process.outputStream.flush()
        } catch (exception: IOException) {
            logger.error(exception) { "Unable to execute command \"$command\" on service ${service.serviceId}" }
        }
    }
}
