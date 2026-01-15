package net.voxelpi.voxcloud.server.paper

import com.google.gson.GsonBuilder
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.server.paper.api.extension.dataDirectory
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudTypeAdapters
import net.voxelpi.voxcloud.tether.TetherOperationMode
import org.bukkit.plugin.java.JavaPlugin
import kotlin.io.path.div
import kotlin.io.path.exists
import kotlin.io.path.readText

object PaperServerTetherPlugin : JavaPlugin() {

    lateinit var tether: PaperServerTetherImpl
        private set

    override fun onEnable() {
        // Initialize the tether.
        try {
            // Get the operation mode of the tether.
            val externalTetherModeConfigPath = dataDirectory / "external.json"
            val mode = if (externalTetherModeConfigPath.exists()) {
                slF4JLogger.info("Starting cloud tether in external operation mode.")
                val gson = GsonBuilder().apply {
                    registerVoxCloudTypeAdapters()
                }.create()
                gson.fromJson<TetherOperationMode.External>(externalTetherModeConfigPath.readText(), TetherOperationMode.External::class.java)
            } else {
                TetherOperationMode.Managed
            }

            // Create the tether.
            tether = PaperServerTetherImpl(this, mode)
        } catch (exception: Throwable) {
            // If anything goes wrong during the initialization, kill the server.
            slF4JLogger.error("Failed to start server tether, stopping instance", exception)
            server.shutdown()
        }
    }

    override fun onDisable() {
        // Destroy the tether.
        if (this::tether.isInitialized) {
            runBlocking { tether.destroy() }
        }
    }
}
