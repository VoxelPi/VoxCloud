package net.voxelpi.voxcloud.cloud.player

import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.voxcloud.cloud.CloudNodeImpl
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerTagPacket
import net.voxelpi.voxcloud.cloud.user.CloudUserImpl
import java.time.Duration
import java.time.Instant

interface AsyncCloudPlayerImpl : AsyncCloudPlayer {

    override val id: CloudId
        get() = CloudId.Simple(uniqueId, username)

    override val minecraftIdentity: MinecraftIdentity
        get() = MinecraftIdentity(uniqueId, username)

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
        return CloudNode.get().cloudUserSessionService.playTime(this.user())
    }

    override suspend fun firstOnline(): Instant {
        return CloudNode.get().cloudUserSessionService.firstOnline(this.user())
    }

    override fun sendToServer(id: CloudId, silent: Boolean) {
        (CloudNode.get() as CloudNodeImpl).cloudLink.sendPacketToProxy(ProxyBoundSendPlayersToServerPacket(setOf(uniqueId), id, silent))
    }

    override fun sendToAnyServer(tags: Set<Key>, silent: Boolean) {
        (CloudNode.get() as CloudNodeImpl).cloudLink.sendPacketToProxy(ProxyBoundSendPlayersToServerTagPacket(setOf(uniqueId), tags, silent))
    }

    override fun user(): CloudUser {
        return CloudUserImpl((CloudNode.get() as CloudNodeImpl).cloudUserService, uniqueId, username)
    }
}
