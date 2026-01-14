package net.voxelpi.voxcloud.tether

import net.voxelpi.voxcloud.cloud.NodeImpl
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.tether.api.Tether
import net.voxelpi.voxcloud.tether.link.InstanceHeartbeat
import net.voxelpi.voxcloud.tether.message.TetherMessageService
import java.lang.System

abstract class TetherImpl(
    val mode: TetherOperationMode,
) : NodeImpl(), Tether {

    override val id: CloudId = when (mode) {
        is TetherOperationMode.External -> CloudId.fromName(mode.name)
        TetherOperationMode.Managed -> System.getenv("VOXCLOUD_INSTANCE_ID")?.let(CloudId::fromQualifier)
            ?: throw IllegalStateException("The \"VOXCLOUD_INSTANCE_ID\" environment variable is not set")
    }

    abstract override val config: TetherConfig

    abstract val heartbeat: InstanceHeartbeat

    abstract override val messageService: TetherMessageService
}
