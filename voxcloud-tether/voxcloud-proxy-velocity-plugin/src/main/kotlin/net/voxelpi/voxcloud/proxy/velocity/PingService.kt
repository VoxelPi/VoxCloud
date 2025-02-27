package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.proxy.ProxyPingEvent
import com.velocitypowered.api.proxy.ProxyServer
import net.kyori.adventure.text.minimessage.MiniMessage.miniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.cloud.config.ProxyConfig

class PingService(
    private val proxy: ProxyServer,
    private val plugin: VelocityProxyTetherPlugin,
    config: ProxyConfig.PingResponse,
) {
    var config: ProxyConfig.PingResponse = config

    init {
        proxy.eventManager.register(plugin, this)
    }

    @Subscribe
    fun handle(event: ProxyPingEvent) {
        val motd = miniMessage().deserialize(
            config.motd.joinToString("\n"),
            Placeholder.unparsed("version", VoxCloudBuildParameters.VERSION),
            Placeholder.unparsed("branch", VoxCloudBuildParameters.GIT_BRANCH),
            Placeholder.unparsed("commit", VoxCloudBuildParameters.GIT_COMMIT.substring(0..6)),
        )
        event.ping = event.ping.asBuilder().apply {
            description(motd)
            maximumPlayers(config.maxPlayers)
        }.build()
    }
}
