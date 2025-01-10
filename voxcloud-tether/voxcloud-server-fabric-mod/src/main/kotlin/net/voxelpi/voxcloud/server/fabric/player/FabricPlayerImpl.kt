package net.voxelpi.voxcloud.server.fabric.player

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.audience.ForwardingAudience
import net.minecraft.server.network.ServerPlayerEntity
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.server.fabric.api.player.FabricPlayer
import java.util.UUID

class FabricPlayerImpl(
    private val minecraftPLayer: ServerPlayerEntity,
) : FabricPlayer, ForwardingAudience.Single {

    override val uniqueId: UUID
        get() = minecraftPLayer.uuid

    override val username: String
        get() = minecraftPLayer.gameProfile.name

    override val proxy: CloudProxy
        get() = TODO("Not yet implemented")
    override val server: CloudServer
        get() = TODO("Not yet implemented")

    override fun audience(): Audience {
        return minecraftPLayer
    }
}
