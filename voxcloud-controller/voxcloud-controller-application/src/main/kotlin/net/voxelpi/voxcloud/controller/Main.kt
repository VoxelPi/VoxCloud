package net.voxelpi.voxcloud.controller

import org.apache.commons.cli.DefaultParser
import org.apache.commons.cli.Options
import org.apache.commons.cli.help.HelpFormatter

fun main(args: Array<String>) {
    // Parse command line options.
    val options = Options().apply {
        addOption("s", "safe", false, "Starts the cloud in safe mode")
        addOption("h", "help", false, "Prints this message")
    }
    val parser = DefaultParser()
    val cmd = parser.parse(options, args, null, true)

    // Check if the help page should be displayed.
    if (cmd.hasOption("h")) {
        val formatter = HelpFormatter.builder().get()
        formatter.printHelp("voxcloud", "VoxCloud", options, "", true)
        return
    }

    // Start the controller
    val controllerOptions = ControllerOptions(
        cmd.hasOption("s"),
    )
    ControllerImpl.start(controllerOptions)
}
