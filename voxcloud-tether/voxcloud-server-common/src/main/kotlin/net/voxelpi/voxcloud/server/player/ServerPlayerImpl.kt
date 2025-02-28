package net.voxelpi.voxcloud.server.player

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.player.CloudPlayerImpl
import net.voxelpi.voxcloud.server.api.ServerTether
import net.voxelpi.voxcloud.server.api.player.ServerPlayer

interface ServerPlayerImpl : CloudPlayerImpl, ServerPlayer {

    override val proxyId: CloudId
        get() = properties[PlayerProperties.PROXY]!!

    override val serverId: CloudId
        get() = ServerTether.get().instance.id
}
