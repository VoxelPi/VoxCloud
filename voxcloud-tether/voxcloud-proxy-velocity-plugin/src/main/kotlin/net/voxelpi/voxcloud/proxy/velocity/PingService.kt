package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.proxy.ProxyPingEvent
import com.velocitypowered.api.proxy.ProxyServer
import net.voxelpi.voxcloud.VoxCloudBuildParameters

class PingService(
    private val proxy: ProxyServer,
    private val plugin: VelocityProxyTetherPlugin,
) {
    init {
        proxy.eventManager.register(plugin, this)
    }

    @Subscribe
    fun handle(event: ProxyPingEvent) {
        event.ping = event.ping.asBuilder().apply {
            description(plugin.tether.messageService.motd(VoxCloudBuildParameters.GIT_COMMIT.substring(0..6)))
            maximumPlayers(100)
        }.build()
    }
}
