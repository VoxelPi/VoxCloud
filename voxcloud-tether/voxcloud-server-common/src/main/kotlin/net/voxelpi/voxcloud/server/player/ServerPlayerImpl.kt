package net.voxelpi.voxcloud.server.player

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerImpl
import net.voxelpi.voxcloud.server.api.ServerCloudBridge
import net.voxelpi.voxcloud.server.api.player.ServerPlayer

interface ServerPlayerImpl : AbstractCloudPlayerImpl, ServerPlayer {

    override val proxyId: CloudId
        get() = properties[PlayerProperties.PROXY]!!

    override val serverId: CloudId
        get() = ServerCloudBridge.server.id
}
