package net.voxelpi.voxcloud.server.fabric

import net.fabricmc.api.DedicatedServerModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.loader.api.FabricLoader
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences
import net.kyori.adventure.text.logger.slf4j.ComponentLogger

object FabricServerTetherMod : DedicatedServerModInitializer {

    const val MOD_ID = "voxcloud"

    val modContainer = FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow()

    val configDirectory = FabricLoader.getInstance().configDir.resolve("voxcloud")

    private var _adventure: MinecraftServerAudiences? = null
    val adventure: MinecraftServerAudiences
        get() {
            check(_adventure != null) { "Tried to access Adventure without a running server!" }
            return _adventure!!
        }

    val logger: ComponentLogger = ComponentLogger.logger("Varp")

    lateinit var tether: FabricServerTetherImpl
        private set

    override fun onInitializeServer() {
        ServerLifecycleEvents.SERVER_STARTED.register { server ->
            // Initialize the tether.
            try {
                _adventure = MinecraftServerAudiences.of(server)
                tether = FabricServerTetherImpl(server, this)
            } catch (exception: Throwable) {
                // If anything goes wrong during the initialization, kill the server.
                logger.error("Failed to start server tether, stopping instance", exception)
                server.stopServer()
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
