package net.voxelpi.voxcloud.server.paper

import org.bukkit.plugin.java.JavaPlugin

class PaperServerTetherPlugin : JavaPlugin() {

    lateinit var tether: PaperServerTetherImpl

    override fun onEnable() {
        // Initialize the tether.
        tether = PaperServerTetherImpl(this, server)
    }

    override fun onDisable() {
        // Destroy the tether.
        tether.destroy()
    }
}
