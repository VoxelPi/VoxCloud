package net.voxelpi.voxcloud.proxy.velocity

import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.proxy.ProxyPingEvent
import com.velocitypowered.api.proxy.ProxyServer
import net.kyori.adventure.text.minimessage.MiniMessage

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
            description(MiniMessage.miniMessage().deserialize("<b><color:#fbf236>>></color> <color:#99e550>Vox</color><color:#64e4d9>Cloud</color> <color:#fbf236><<</color></b>       <dark_gray>[<gray>MC <white>1.21.4</white></gray>]</dark_gray>\n<dark_gray>(<gray>+</gray>)</dark_gray> <gray>This is a <red>development </red>network</gray>"))
            maximumPlayers(100)
        }.build()
    }
}
