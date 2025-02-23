package net.voxelpi.voxcloud.controller.player

import net.voxelpi.voxcloud.cloud.api.storage.property.PropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSet
import net.voxelpi.voxcloud.cloud.player.CloudPlayerImpl
import net.voxelpi.voxcloud.controller.api.player.ControllerCloudPlayer
import net.voxelpi.voxcloud.controller.instance.proxy.ControllerProxyImpl
import net.voxelpi.voxcloud.controller.instance.server.ControllerServerImpl
import java.util.UUID

class ControllerCloudPlayerImpl : ControllerCloudPlayer, CloudPlayerImpl {

    override val uniqueId: UUID
        get() = TODO("Not yet implemented")

    override val username: String
        get() = TODO("Not yet implemented")

    override val properties: PropertyMap
        get() = TODO("Not yet implemented")

    override val tags: TagSet
        get() = TODO("Not yet implemented")

    override val proxy: ControllerProxyImpl
        get() = TODO("Not yet implemented")

    override val server: ControllerServerImpl?
        get() = TODO("Not yet implemented")
}
