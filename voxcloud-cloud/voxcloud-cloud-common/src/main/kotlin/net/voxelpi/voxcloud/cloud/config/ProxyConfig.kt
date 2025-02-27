package net.voxelpi.voxcloud.cloud.config

import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@JvmRecord
@ConfigSerializable
data class ProxyConfig(
    val tabList: TabList,
    val serverList: PingResponse,
) : ProxyBoundPacket {

    @JvmRecord
    @ConfigSerializable
    data class TabList(
        val header: List<String>,
        val footer: List<String>,
    )

    @JvmRecord
    @ConfigSerializable
    data class PingResponse(
        val motd: List<String>,
        val maxPlayers: Int,
    )
}
