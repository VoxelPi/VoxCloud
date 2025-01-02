package net.voxelpi.voxcloud.server.paper

import org.bukkit.plugin.java.JavaPlugin

class PaperServerTetherPlugin : JavaPlugin() {

    lateinit var tether: PaperServerTetherImpl

    override fun onEnable() {
        // Initialize the tether.
        try {
            tether = PaperServerTetherImpl(this, server)
        } catch (exception: Exception) {
            slF4JLogger.error("Failed to start proxy tether, stopping instance", exception)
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
