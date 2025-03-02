package net.voxelpi.voxcloud.cloud.player

import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.voxcloud.cloud.CloudNodeImpl
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayer
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToLobbyPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerPacket
import net.voxelpi.voxcloud.cloud.link.protocol.proxybound.ProxyBoundSendPlayersToServerTagPacket
import net.voxelpi.voxcloud.cloud.user.CloudUserImpl
import java.time.Duration
import java.time.Instant

interface CloudPlayerImpl : CloudPlayer {

    override val id: CloudId
        get() = CloudId.Simple(uniqueId, username)

    override val minecraftIdentity: MinecraftIdentity
        get() = MinecraftIdentity(uniqueId, username)

    override val minecraftProfile: MinecraftProfile
        get() = properties[PlayerProperties.MINECRAFT_PROFILE]!!

    override fun playTime(): Duration {
        val previousPlayTime = Duration.ofSeconds(properties[PlayerProperties.PREVIOUS_PLAY_TIME]!!)
        val currentPlayTime = properties[PlayerProperties.SESSION]!!.duration
        return previousPlayTime + currentPlayTime
    }

    override fun firstOnline(): Instant {
        return Instant.ofEpochSecond(properties[PlayerProperties.FIRST_ONLINE]!!)
    }

    override fun sendToServer(id: CloudId, silent: Boolean) {
        (CloudNode.get() as CloudNodeImpl).cloudLink.sendPacketToProxy(ProxyBoundSendPlayersToServerPacket(setOf(uniqueId), id, silent))
    }

    override fun sendToAnyServer(tags: Set<Key>, silent: Boolean) {
        (CloudNode.get() as CloudNodeImpl).cloudLink.sendPacketToProxy(ProxyBoundSendPlayersToServerTagPacket(setOf(uniqueId), tags, silent))
    }

    override fun sendToAnyLobby(silent: Boolean) {
        (CloudNode.get() as CloudNodeImpl).cloudLink.sendPacketToProxy(ProxyBoundSendPlayersToLobbyPacket(setOf(uniqueId), silent))
    }

    override fun user(): CloudUser {
        return CloudUserImpl((CloudNode.get() as CloudNodeImpl).cloudUserService, uniqueId, username)
    }
}
