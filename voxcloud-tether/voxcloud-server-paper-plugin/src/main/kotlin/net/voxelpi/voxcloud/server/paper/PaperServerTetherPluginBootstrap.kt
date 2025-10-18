package net.voxelpi.voxcloud.server.paper

import io.papermc.paper.plugin.bootstrap.BootstrapContext
import io.papermc.paper.plugin.bootstrap.PluginBootstrap
import io.papermc.paper.plugin.bootstrap.PluginProviderContext
import org.bukkit.plugin.java.JavaPlugin

@Suppress("UnstableApiUsage")
class PaperServerTetherPluginBootstrap : PluginBootstrap {

    override fun bootstrap(p0: BootstrapContext) {}

    override fun createPlugin(context: PluginProviderContext): JavaPlugin {
        return PaperServerTetherPlugin
    }
}
