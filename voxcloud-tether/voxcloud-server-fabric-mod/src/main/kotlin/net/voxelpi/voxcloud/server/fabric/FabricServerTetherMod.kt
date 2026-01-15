package net.voxelpi.voxcloud.server.fabric

import com.google.gson.GsonBuilder
import kotlinx.coroutines.runBlocking
import net.fabricmc.api.DedicatedServerModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.loader.api.FabricLoader
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences
import net.kyori.adventure.text.logger.slf4j.ComponentLogger
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudTypeAdapters
import net.voxelpi.voxcloud.tether.TetherOperationMode
import kotlin.io.path.div
import kotlin.io.path.exists
import kotlin.io.path.readText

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
                // Get the operation mode of the tether.
                val externalTetherModeConfigPath = configDirectory / "external.json"
                val mode = if (externalTetherModeConfigPath.exists()) {
                    logger.info("Starting cloud tether in external operation mode.")
                    val gson = GsonBuilder().apply {
                        registerVoxCloudTypeAdapters()
                    }.create()
                    gson.fromJson<TetherOperationMode.External>(externalTetherModeConfigPath.readText(), TetherOperationMode.External::class.java)
                } else {
                    TetherOperationMode.Managed
                }

                // Create the adventure server audience.
                _adventure = MinecraftServerAudiences.of(server)

                // Create the tether.
                tether = FabricServerTetherImpl(server, this, mode)
            } catch (exception: Throwable) {
                // If anything goes wrong during the initialization, kill the server.
                logger.error("Failed to start server tether, stopping instance", exception)
                server.stopServer()
            }
        }
        ServerLifecycleEvents.SERVER_STOPPING.register { server ->
            // Destroy the tether.
            if (this::tether.isInitialized) {
                runBlocking { tether.destroy() }
            }
        }
    }
}
