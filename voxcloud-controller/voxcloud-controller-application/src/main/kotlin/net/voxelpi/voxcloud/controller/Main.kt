package net.voxelpi.voxcloud.controller

import org.apache.commons.cli.DefaultParser
import org.apache.commons.cli.Options

fun main(args: Array<String>) {
    // Parse command line options.
    val options = Options().apply {
        addOption("s", "save", false, "Starts the cloud in save mode")
    }
    val parser = DefaultParser()
    val cmd = parser.parse(options, args)

    // Start the controller
    val controllerOptions = ControllerOptions(
        cmd.hasOption("s"),
    )
    ControllerImpl.start(controllerOptions)
}
