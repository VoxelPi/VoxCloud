package net.voxelpi.voxcloud.cloud.api

import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.instance.CloudInstanceService
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault

/**
 * A node that is connected to the cloud.
 */
public interface CloudNode {

    /**
     * The cloud id of the node.
     */
    public val id: CloudId

    /**
     * The name of the node.
     */
    public val name: String
        get() = id.name

    /**
     * The link of the cloud.
     */
    public val cloudLink: CloudLink

    /**
     * The vault of the cloud.
     */
    public val cloudVault: CloudVault

    /**
     * The cache of the cloud.
     */
    public val cloudCache: CloudCache

    /**
     * The instance service.
     */
    public val instanceService: CloudInstanceService

    /**
     * The minecraft profile provider.
     */
    public val minecraftProfileProvider: MinecraftProfileProvider
}
