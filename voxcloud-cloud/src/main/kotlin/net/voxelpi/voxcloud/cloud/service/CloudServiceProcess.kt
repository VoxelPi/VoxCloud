package net.voxelpi.voxcloud.cloud.service

import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.api.service.proxy.NetworkProxy
import net.voxelpi.voxcloud.api.service.server.NetworkServer
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.io.path.name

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

    private fun generateCommand(): List<String> {
        val args = mutableListOf("java")

        when (service) {
            is NetworkServer -> {}
            is NetworkProxy -> {
                args.addAll(listOf("-Xms512M", "-Xmx512M", "-XX:+UseG1GC", "-XX:G1HeapRegionSize=4M", "-XX:+UnlockExperimentalVMOptions", "-XX:+ParallelRefProcEnabled", "-XX:+AlwaysPreTouch"))
            }
        }

        // Specify application
        args.add("-jar")
        args.add(service.applicationPath!!.toAbsolutePath().normalize().toString())

        if (service is NetworkServer) {
            args.add("--nogui")
        }

        return args
    }

    fun start() {
        val environmentVariables: Map<String, String> = emptyMap()
        val command = generateCommand()
        logger.info { "STARTING SERVICE. command=\"$command\"" }

        try {
            val processBuilder = ProcessBuilder(command).apply {
                directory(service.directory.toFile())
//                environment().putAll(environmentVariables)
                for ((variable, value) in environment()) {
                    logger.info { "VARIABLE: $variable = $value" }
                }
            }

            process = processBuilder.start()
        } catch (exception: Exception) {
            logger.error(exception) { "Unable to start the process of service ${service.serviceId}" }
        }
    }

    fun stop() {
        // Check that process is already created.
        val process = process ?: return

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
        } catch (_: InterruptedException) {}

        // Stop the service by force.
        forceStop()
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
