package net.voxelpi.voxcloud.cloud.player

import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.NodeCloudBridge
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.api.player.state.CloudPlayerState
import net.voxelpi.voxcloud.cloud.api.player.state.MutableCloudPlayerState
import net.voxelpi.voxcloud.cloud.api.user.state.CloudUserState
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerTagPacket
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
        return NodeCloudBridge.cloud.userSessionService.playTime(this)
    }

    override suspend fun firstOnline(): Instant {
        return NodeCloudBridge.cloud.userSessionService.firstOnline(this)
    }

    override fun sendToServer(id: CloudId, silent: Boolean) {
        NodeCloudBridge.link.sendPacketToProxy(ProxyBoundSendPlayersToServerPacket(setOf(uniqueId), id, silent))
    }

    override fun sendToAnyServer(tags: Set<Key>, silent: Boolean) {
        NodeCloudBridge.link.sendPacketToProxy(ProxyBoundSendPlayersToServerTagPacket(setOf(uniqueId), tags, silent))
    }

    override suspend fun playerState(): CloudPlayerState {
        return MutableCloudPlayerState(entity.entityState().mutableCopy())
    }

    override suspend fun userState(): CloudUserState {
        return playerState().userState()
    }
}
