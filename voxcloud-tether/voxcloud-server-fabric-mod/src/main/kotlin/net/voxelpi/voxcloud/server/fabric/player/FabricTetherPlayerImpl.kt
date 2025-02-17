package net.voxelpi.voxcloud.server.fabric.player

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.audience.ForwardingAudience
import net.minecraft.server.network.ServerPlayerEntity
import net.voxelpi.voxcloud.cloud.api.instance.proxy.CloudProxy
import net.voxelpi.voxcloud.cloud.api.instance.server.CloudServer
import net.voxelpi.voxcloud.cloud.api.storage.property.MutableSyncedPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.server.fabric.FabricServerTetherImpl
import net.voxelpi.voxcloud.server.fabric.api.player.FabricTetherPlayer
import java.util.UUID

class FabricTetherPlayerImpl(
    private val tether: FabricServerTetherImpl,
    private val minecraftPLayer: ServerPlayerEntity,
    override val properties: MutableSyncedPropertyMap,
    override val tags: MonitoredTagSet,
) : FabricTetherPlayer, ForwardingAudience.Single {

    override val uniqueId: UUID
        get() = minecraftPLayer.uuid

    override val username: String
        get() = minecraftPLayer.gameProfile.name

    override val proxy: CloudProxy
        get() = TODO("Not yet implemented")

    override val server: CloudServer?
        get() = tether.instance

    override fun audience(): Audience {
        return minecraftPLayer
    }

    fun cleanup() {
        properties.cleanup()
        tags.cleanup()
    }
}
