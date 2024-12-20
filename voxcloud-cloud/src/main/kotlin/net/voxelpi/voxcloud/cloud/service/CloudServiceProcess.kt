package net.voxelpi.voxcloud.cloud.service

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import net.voxelpi.voxcloud.network.api.service.server.NetworkServer
import java.io.IOException
import java.util.concurrent.TimeUnit

class CloudServiceProcess(
    val service: CloudService,
) {

    /**
     * The process handle.
     */
    private var process: Process? = null

    /**
     * The logger.
     */
    private val logger = KotlinLogging.logger {}

    public val alive: Boolean
        get() = process?.isAlive == true

    private fun generateCommand(): List<String> {
        val args = mutableListOf("java")

        when (service) {
            is NetworkServer -> {
                args.add("-Dcom.mojang.eula.agree=true")
            }
            is NetworkProxy -> {
                args.addAll(listOf("-Xms512M", "-Xmx512M", "-XX:+UseG1GC", "-XX:G1HeapRegionSize=4M", "-XX:+UnlockExperimentalVMOptions", "-XX:+ParallelRefProcEnabled", "-XX:+AlwaysPreTouch"))
            }
        }

        // Specify application
        args.add("-jar")
        args.add(service.applicationPath().toAbsolutePath().normalize().toString())

        when (service) {
            is NetworkServer -> {
                args.add("--nogui")
            }
            is NetworkProxy -> {
                args.add("-p")
                args.add(service.port.toString())
            }
        }

        return args
    }

    fun start() {
        if (alive) {
            return
        }

        val environmentVariables: Map<String, String> = emptyMap()
        val command = generateCommand()

        try {
            val processBuilder = ProcessBuilder(command).apply {
                directory(service.directory.toFile())
//                environment().putAll(environmentVariables)
            }

            process = processBuilder.start()
        } catch (exception: Exception) {
            logger.error(exception) { "Unable to start the process of service ${service.serviceId}" }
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
            is NetworkServer -> executeCommand("stop")
            is NetworkProxy -> executeCommand("end")
        }

        // Try stopping the service.
        try {
            if (process.waitFor(5L, TimeUnit.SECONDS)) {
                // Check the return value of the service process.
                val exitValue = process.exitValue()
                if (exitValue != 0) {
                    logger.warn { "Process of service ${service.serviceId} exited with value $exitValue." }
                }

                // Reset the process
                this.process = null

                return
            }
        } catch (_: IllegalThreadStateException) {
        } catch (_: InterruptedException) {
        }

        // Stop the service by force.
        forceStop()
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
