package net.voxelpi.voxcloud.cloud.api

import net.voxelpi.event.EventScope
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault

public interface NodeAccess {

    /**
     * The cloud access of the node.
     */
    public val cloud: CloudContext

    /**
     * The event scope of the node.
     */
    public val eventScope: EventScope

    /**
     * The link of the node.
     */
    public val link: CloudLink

    /**
     * The vault of the node.
     */
    public val vault: CloudVault

    /**
     * The cache of the node.
     */
    public val cache: CloudCache
}
