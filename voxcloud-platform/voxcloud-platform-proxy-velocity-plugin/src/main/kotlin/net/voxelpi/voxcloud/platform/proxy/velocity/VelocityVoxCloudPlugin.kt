package net.voxelpi.voxcloud.platform.proxy.velocity

import com.google.inject.Inject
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
import net.voxelpi.voxcloud.network.api.service.proxy.NetworkProxy
import net.voxelpi.voxcloud.platform.proxy.velocity.api.VoxCloudVelocityPlatform
import net.voxelpi.voxcloud.platform.proxy.velocity.api.player.VelocityPlayerService
import net.voxelpi.voxcloud.platform.proxy.velocity.player.VelocityPlayerServiceImpl
import org.slf4j.Logger
import java.nio.file.Path

@Plugin(
    id = "voxcloud",
    name = "VoxCloud",
    version = VoxCloudBuildParameters.VERSION,
    description = "The VoxCloud platform implementation for Velocity",
    authors = ["VoxelPi"],
    dependencies = [Dependency(id = "luckperms", optional = true)]
)
class VelocityVoxCloudPlugin @Inject constructor(
    val proxy: ProxyServer,
    val logger: Logger,
    @DataDirectory val dataDirectory: Path,
) : VoxCloudVelocityPlatform {

    lateinit var pluginContainer: PluginContainer
        private set

    override val service: NetworkProxy
        get() = TODO("Not yet implemented")

    override lateinit var platformPlayerService: VelocityPlayerService
        private set

    @Subscribe(order = PostOrder.FIRST)
    fun handle(event: ProxyInitializeEvent) {
        // Register platform implementation.
        VoxCloudVelocityPlatform.register(this)

        // Load plugin meta data.
        pluginContainer = proxy.pluginManager.fromInstance(this).get()

        // Load services
        platformPlayerService = VelocityPlayerServiceImpl(proxy)
    }

    @Subscribe(order = PostOrder.LAST)
    fun handle(event: ProxyShutdownEvent) {
        // Unregister platform implementation.
        VoxCloudVelocityPlatform.unregister()
    }
}
