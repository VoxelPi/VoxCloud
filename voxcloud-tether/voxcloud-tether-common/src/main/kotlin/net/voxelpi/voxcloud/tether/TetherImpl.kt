package net.voxelpi.voxcloud.tether

import net.voxelpi.voxcloud.cloud.CloudNodeImpl
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.tether.api.Tether
import net.voxelpi.voxcloud.tether.link.InstanceHeartbeat
import net.voxelpi.voxcloud.tether.message.TetherMessageService

abstract class TetherImpl : CloudNodeImpl(), Tether {

    override val id: CloudId = CloudId.fromQualifier(System.getenv("VOXCLOUD_INSTANCE_ID"))

    abstract override val config: TetherConfig

    abstract val heartbeat: InstanceHeartbeat

    abstract override val messageService: TetherMessageService
}
