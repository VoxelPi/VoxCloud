package net.voxelpi.voxcloud.cloud.config

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.link.protocol.proxybound.ProxyBoundPacket
import net.voxelpi.voxcloud.cloud.api.util.ResourcePackService.ResourcePackSource
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@JvmRecord
@ConfigSerializable
data class ProxyConfig(
    val joinQueues: JoinQueues,
    val tabList: TabList,
    val serverList: PingResponse,
    val resourcePack: ResourcePackSource,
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
        val showSamplePlayers: Boolean,
        val protocolText: String?,
    )

    @JvmRecord
    @ConfigSerializable
    data class JoinQueues(
        val queues: Map<String, Queue>,
    ) {

        @JvmRecord
        @ConfigSerializable
        data class Queue(
            val name: String,
            val tags: Set<Key>,
        )
    }
}
