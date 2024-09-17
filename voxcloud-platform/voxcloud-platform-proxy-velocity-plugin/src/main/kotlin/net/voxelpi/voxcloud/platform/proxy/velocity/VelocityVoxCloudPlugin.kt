package net.voxelpi.voxcloud.platform.proxy.velocity

import com.velocitypowered.api.event.PostOrder
import com.velocitypowered.api.event.Subscribe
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
import javax.inject.Inject

@Plugin(
    id = "voxcloud",
    name = "VoxCloud",
    version = VoxCloudBuildParameters.VERSION,
    description = "The VoxCloud platform implementation for Velocity",
    authors = ["VoxelPi"],
    dependencies = [Dependency(id = "luckperms")]
)
class VelocityVoxCloudPlugin @Inject constructor(
    val proxy: ProxyServer,
    val logger: Logger,
    @DataDirectory val dataDirectory: Path,
) {
    lateinit var pluginContainer: PluginContainer
        private set

    @Subscribe(order = PostOrder.FIRST)
    fun handle(event: ProxyInitializeEvent) {
        pluginContainer = proxy.pluginManager.getPlugin("voxcloud").get()
    }

    @Subscribe(order = PostOrder.LAST)
    fun handle(event: ProxyShutdownEvent) {}
}
