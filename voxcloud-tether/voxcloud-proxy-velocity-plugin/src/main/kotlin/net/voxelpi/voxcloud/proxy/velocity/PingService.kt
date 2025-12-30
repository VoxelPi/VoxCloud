package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.proxy.ProxyPingEvent
import com.velocitypowered.api.proxy.ProxyServer
import com.velocitypowered.api.proxy.server.ServerPing
import net.kyori.adventure.text.minimessage.MiniMessage.miniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.voxelpi.voxcloud.VoxCloudBuildParameters
import net.voxelpi.voxcloud.cloud.config.ProxyConfig

class PingService(
    private val proxy: ProxyServer,
    private val plugin: VelocityProxyTetherPlugin,
    var config: ProxyConfig.PingResponse,
) {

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

            // Set protocol text if present.
            config.protocolText?.let { text ->
                version(ServerPing.Version(1, text))
            }

            // Set player sample.
            if (config.showSamplePlayers) {
                samplePlayers(proxy.allPlayers.map { player -> ServerPing.SamplePlayer(player.username, player.uniqueId) })
            } else {
                clearSamplePlayers()
            }
        }.build()
    }
}
