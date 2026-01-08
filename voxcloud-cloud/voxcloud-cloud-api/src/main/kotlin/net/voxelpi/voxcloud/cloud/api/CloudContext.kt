package net.voxelpi.voxcloud.cloud.api

import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityService
import net.voxelpi.voxcloud.cloud.api.instance.AsyncCloudInstanceService
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import net.voxelpi.voxcloud.cloud.api.user.AsyncCloudUserService
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSessionService

public interface CloudContext {

    /**
     * The entity service of the cloud.
     */
    public val entityService: CloudEntityService

    /**
     * The player service of the cloud.
     */
    public val playerService: AsyncCloudPlayerService

    /**
     * The instance service of the cloud.
     */
    public val instanceService: AsyncCloudInstanceService

    /**
     * The cloud user service of the node.
     */
    public val userService: AsyncCloudUserService

    /**
     * The cloud user session provider of the node.
     */
    public val userSessionService: CloudUserSessionService

    /**
     * The minecraft profile provider of the cloud.
     */
    public val minecraftProfileProvider: MinecraftProfileProvider
}
