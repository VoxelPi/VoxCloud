package net.voxelpi.voxcloud.proxy.velocity.player

import com.velocitypowered.api.proxy.Player
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.storage.property.MutableSyncedPropertyMap
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityTetherPlayer
import java.util.UUID

class VelocityTetherPlayerImpl(
    private val tether: VelocityProxyTetherImpl,
    val velocityPlayer: Player,
    override val properties: MutableSyncedPropertyMap,
) : VelocityTetherPlayer {

    override val uniqueId: UUID
        get() = velocityPlayer.uniqueId

    override val username: String
        get() = velocityPlayer.username

    override val proxy: CloudProxy
        get() = tether.instance

    override val server: CloudServer
        get() = TODO("Not yet implemented")

    fun cleanup() {
        properties.cleanup()
    }
}
