package net.voxelpi.voxcloud.tether

import net.voxelpi.voxcloud.cloud.NodeImpl
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstanceLifecycleState
import net.voxelpi.voxcloud.cloud.link.protocol.controllerbound.ControllerBoundInstanceLifecycleUpdatePacket
import net.voxelpi.voxcloud.tether.api.Tether
import net.voxelpi.voxcloud.tether.link.InstanceHeartbeat
import net.voxelpi.voxcloud.tether.message.TetherMessageService

abstract class TetherImpl : NodeImpl(), Tether {

    override val id: CloudId = CloudId.fromQualifier(System.getenv("VOXCLOUD_INSTANCE_ID"))

    abstract override val config: TetherConfig

    abstract val heartbeat: InstanceHeartbeat

    abstract override val messageService: TetherMessageService

    fun sendLifecycleUpdate(state: InstanceLifecycleState) {
        link.sendPacketToController(ControllerBoundInstanceLifecycleUpdatePacket(id, state))
    }
}
