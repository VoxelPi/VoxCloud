package net.voxelpi.voxcloud.controller

import org.apache.commons.cli.DefaultParser
import org.apache.commons.cli.HelpFormatter
import org.apache.commons.cli.Options

fun main(args: Array<String>) {
    // Parse command line options.
    val options = Options().apply {
        addOption("s", "save", false, "Starts the cloud in save mode")
        addOption("h", "help", false, "Prints this message")
    }
    val parser = DefaultParser()
    val cmd = parser.parse(options, args, null, true)

    // Check if the help page should be displayed.
    if (cmd.hasOption("h")) {
        val formatter = HelpFormatter()
        formatter.printHelp("voxcloud", options)
        return
    }

    // Start the controller
    val controllerOptions = ControllerOptions(
        cmd.hasOption("s"),
    )
    ControllerImpl.start(controllerOptions)
}
