package net.voxelpi.voxcloud.platform.server.paper

import net.voxelpi.mclib.api.storage.ConfigurationWrapper
import net.voxelpi.mclib.server.paper.api.serialization.configurate.PaperMCLibConfigurateSerializers
import net.voxelpi.voxcloud.network.api.service.server.NetworkServer
import net.voxelpi.voxcloud.platform.server.paper.api.VoxCloudPaperPlatform
import net.voxelpi.voxcloud.platform.server.paper.player.PaperPlayerServiceImpl
import org.bukkit.plugin.java.JavaPlugin
import org.spongepowered.configurate.gson.GsonConfigurationLoader

class PaperVoxCloudPlugin : JavaPlugin(), VoxCloudPaperPlatform {

    private val configWrapper: ConfigurationWrapper<PaperVoxCloudConfiguration> = ConfigurationWrapper.create(
        dataPath.resolve("config.json"),
        GsonConfigurationLoader.builder(),
        listOf(PaperMCLibConfigurateSerializers.serializers),
    )

    val config: PaperVoxCloudConfiguration
        get() = configWrapper.config

    override val service: NetworkServer
        get() = TODO("Not yet implemented")

    override lateinit var platformPlayerService: PaperPlayerServiceImpl
        private set

    override fun onEnable() {
        // Register platform implementation.
        VoxCloudPaperPlatform.register(this)

        // Create services.
        platformPlayerService = PaperPlayerServiceImpl(this)
    }

    override fun onDisable() {
        // Unregister platform implementation.
        VoxCloudPaperPlatform.unregister()
    }
}
