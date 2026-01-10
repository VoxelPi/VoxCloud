package net.voxelpi.voxcloud.server.player

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.player.AbstractCloudPlayerImpl
import net.voxelpi.voxcloud.server.AbstractServerContextImpl
import net.voxelpi.voxcloud.server.api.player.ServerPlayer

interface AbstractServerPlayerImpl : AbstractCloudPlayerImpl, ServerPlayer {

    override val server: AbstractServerContextImpl

    override val proxyId: CloudId
        get() = properties[PlayerProperties.PROXY]!!
}
