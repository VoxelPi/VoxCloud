package net.voxelpi.voxcloud.server.paper

import org.bukkit.plugin.java.JavaPlugin

object PaperServerTetherPlugin : JavaPlugin() {

    lateinit var tether: PaperServerTetherImpl
        private set

    override fun onEnable() {
        // Initialize the tether.
        try {
            tether = PaperServerTetherImpl(this, server)
        } catch (exception: Throwable) {
            // If anything goes wrong during the initialization, kill the server.
            slF4JLogger.error("Failed to start server tether, stopping instance", exception)
            server.shutdown()
        }
    }

    override fun onDisable() {
        // Destroy the tether.
        if (this::tether.isInitialized) {
            tether.destroy()
        }
    }
}
