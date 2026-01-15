package net.voxelpi.voxcloud.proxy.velocity

import com.google.gson.GsonBuilder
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
import kotlinx.coroutines.runBlocking
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.cloud.api.serialization.gson.registerVoxCloudTypeAdapters
import net.voxelpi.voxcloud.tether.TetherOperationMode
import org.slf4j.Logger
import java.nio.file.Path
import kotlin.io.path.div
import kotlin.io.path.exists
import kotlin.io.path.readText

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
    @param:DataDirectory val dataDirectory: Path,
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
            // Get the operation mode of the tether.
            val externalTetherModeConfigPath = dataDirectory / "external.json"
            val mode = if (externalTetherModeConfigPath.exists()) {
                logger.info("Starting cloud tether in external operation mode.")
                val gson = GsonBuilder().apply {
                    registerVoxCloudTypeAdapters()
                }.create()
                gson.fromJson<TetherOperationMode.External>(externalTetherModeConfigPath.readText(), TetherOperationMode.External::class.java)
            } else {
                TetherOperationMode.Managed
            }

            // Create the tether.
            tether = VelocityProxyTetherImpl(this, proxy, logger, mode)
        } catch (exception: Throwable) {
            // If anything goes wrong during the initialization, kill the proxy.
            logger.error("Failed to start proxy tether, stopping instance", exception)
            proxy.shutdown()
        }
    }

    @Subscribe(order = PostOrder.LAST)
    fun handle(event: ProxyShutdownEvent) {
        // Destroy the tether
        if (this::tether.isInitialized) {
            runBlocking { tether.destroy() }
        }
    }
}
