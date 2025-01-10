package net.voxelpi.voxcloud.server.fabric

import net.fabricmc.api.DedicatedServerModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.loader.api.FabricLoader
import net.kyori.adventure.text.logger.slf4j.ComponentLogger

object FabricServerTetherMod : DedicatedServerModInitializer {

    const val MOD_ID = "voxcloud"

    val modContainer = FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow()

    val configDirectory = FabricLoader.getInstance().configDir.resolve("voxcloud")

    val logger: ComponentLogger = ComponentLogger.logger("Varp")

    lateinit var tether: FabricServerTetherImpl
        private set

    override fun onInitializeServer() {
        ServerLifecycleEvents.SERVER_STARTED.register { server ->
            // Initialize the tether.
            try {
                tether = FabricServerTetherImpl(server, this)
            } catch (exception: Exception) {
                logger.error("Failed to start server tether, stopping instance", exception)
                server.shutdown()
            }
        }
        ServerLifecycleEvents.SERVER_STOPPING.register { server ->
            // Destroy the tether.
            if (this::tether.isInitialized) {
                tether.destroy()
            }
        }
    }
}
