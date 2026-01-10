package net.voxelpi.voxcloud.cloud.api.user

import net.voxelpi.voxcloud.cloud.api.entity.wrapper.AsyncCloudEntityWrapper

/**
 * A user that has been at least once been online on the network.
 */
public interface AsyncCloudUser : AsyncCloudUserView, AsyncCloudEntityWrapper
