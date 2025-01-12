package net.voxelpi.voxcloud.controller.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform

/**
 * The configuration of a controller instance.
 */
interface ControllerInstanceConfig {

    /**
     * The id of the instance.
     */
    val id: CloudId

    /**
     * The platform of the instance.
     */
    val platform: InstancePlatform

    /**
     * The port of the instance.
     */
    val port: Int
}
