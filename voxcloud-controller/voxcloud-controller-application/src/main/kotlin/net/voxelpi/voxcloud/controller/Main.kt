package net.voxelpi.voxcloud.controller

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.option

class VoxCloudCommand : CliktCommand(name = "voxcloud") {
    val safeMode by option("-s", "--safe", help = "Starts the cloud in safe mode").flag()

    override fun run() {
        val options = ControllerOptions(
            safeMode = safeMode,
        )
        ControllerApplication.start(options)
    }
}

fun main(args: Array<String>) = VoxCloudCommand().main(args)
