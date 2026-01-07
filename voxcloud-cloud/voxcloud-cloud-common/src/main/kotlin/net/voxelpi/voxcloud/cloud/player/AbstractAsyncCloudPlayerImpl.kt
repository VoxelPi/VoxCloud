package net.voxelpi.voxcloud.cloud.player

import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.voxcloud.cloud.CloudContextImpl
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.NodeCloudBridge
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerTagPacket
import net.voxelpi.voxcloud.cloud.user.CloudUserImpl
import java.time.Duration
import java.time.Instant

interface AbstractAsyncCloudPlayerImpl : AsyncCloudPlayer {

    override val minecraftIdentity: MinecraftIdentity
        get() = MinecraftIdentity(uniqueId, name)

    override suspend fun minecraftProfile(): MinecraftProfile {
        return properties[PlayerProperties.MINECRAFT_PROFILE]!!
    }

    override suspend fun proxyId(): CloudId {
        return properties[PlayerProperties.PROXY]!!
    }

    override suspend fun serverId(): CloudId? {
        return properties[PlayerProperties.SERVER]
    }

    override suspend fun playTime(): Duration {
        return NodeCloudBridge.cloud.userSessionService.playTime(this.user())
    }

    override suspend fun firstOnline(): Instant {
        return NodeCloudBridge.cloud.userSessionService.firstOnline(this.user())
    }

    override fun sendToServer(id: CloudId, silent: Boolean) {
        NodeCloudBridge.link.sendPacketToProxy(ProxyBoundSendPlayersToServerPacket(setOf(uniqueId), id, silent))
    }

    override fun sendToAnyServer(tags: Set<Key>, silent: Boolean) {
        NodeCloudBridge.link.sendPacketToProxy(ProxyBoundSendPlayersToServerTagPacket(setOf(uniqueId), tags, silent))
    }

    override fun user(): CloudUserImpl {
        return CloudUserImpl((NodeCloudBridge.cloud as CloudContextImpl).userService, uniqueId, name)
    }
}
