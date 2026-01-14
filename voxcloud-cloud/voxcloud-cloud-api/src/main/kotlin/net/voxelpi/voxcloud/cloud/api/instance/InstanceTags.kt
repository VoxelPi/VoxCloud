package net.voxelpi.voxcloud.cloud.api.instance

import net.kyori.adventure.key.Key

public object InstanceTags {

    /**
     * Tag that indicates if an instance is online.
     * This tag is automatically added to an instance by the cloud whilst it is in the "started" lifecycle state.
     */
    public val ONLINE: Key = Key.key("voxcloud", "online")

    /**
     * Tag that indicates if an instance is external, that means not managed by the cloud.
     */
    public val EXTERNAL: Key = Key.key("voxcloud", "external")
}
