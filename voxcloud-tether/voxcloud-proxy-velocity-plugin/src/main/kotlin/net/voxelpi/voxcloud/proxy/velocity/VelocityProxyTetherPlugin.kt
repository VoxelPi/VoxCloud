package net.voxelpi.voxcloud.proxy.velocity

import com.google.inject.Inject
import com.velocitypowered.api.event.PostOrder
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent
import com.velocitypowered.api.plugin.Dependency
import com.velocitypowered.api.plugin.Plugin
import com.velocitypowered.api.plugin.PluginContainer
import com.velocitypowered.api.plugin.annotation.DataDirectory
import com.velocitypowered.api.proxy.ProxyServer
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import org.slf4j.Logger
import java.nio.file.Path
import kotlin.jvm.optionals.getOrNull

@Plugin(
    id = "voxcloud",
    name = "VoxCloud",
    version = VoxCloudBuildParameters.VERSION,
    description = "The VoxCloud proxy tether implementation for Velocity",
    authors = ["VoxelPi"],
    dependencies = [Dependency(id = "luckperms", optional = true), Dependency(id = "mclib")]
)
class VelocityProxyTetherPlugin @Inject constructor(
    val proxy: ProxyServer,
    val logger: Logger,
    @DataDirectory val dataDirectory: Path,
) {
    lateinit var pluginContainer: PluginContainer
        private set

    lateinit var tether: VelocityProxyTetherImpl
        private set

    @Subscribe(order = PostOrder.FIRST)
    fun handle(event: ProxyInitializeEvent) {
        // Load plugin meta data.
        pluginContainer = proxy.pluginManager.fromInstance(this).get()

        // Initialize the tether.
        try {
            tether = VelocityProxyTetherImpl(this, proxy, logger)
        } catch (exception: Exception) {
            logger.error("Failed to start proxy tether, stopping instance", exception)
            proxy.shutdown()
        }
    }

    @Subscribe(order = PostOrder.LAST)
    fun handle(event: ProxyShutdownEvent) {
        // Destroy the tether
        if (this::tether.isInitialized) {
            tether.destroy()
        }
    }

    @Subscribe
    fun handle(event: PlayerChooseInitialServerEvent) {
        // TODO: This should be more generic.
        val lobby = proxy.getServer("lobby-1").getOrNull()
        event.setInitialServer(lobby)
    }
}
