package net.voxelpi.voxcloud.network.api.link

import net.voxelpi.voxcloud.network.api.NetworkId

interface LinkService {

    suspend fun sendPacketToCloud(packet: ByteArray): Result<Unit>

    suspend fun sendPacketToProxy(packet: ByteArray): Result<Unit>

    suspend fun sendPacketToServer(id: NetworkId, packet: ByteArray): Result<Unit>
}
