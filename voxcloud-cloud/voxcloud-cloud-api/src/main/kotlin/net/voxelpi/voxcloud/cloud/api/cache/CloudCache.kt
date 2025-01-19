package net.voxelpi.voxcloud.cloud.api.cache

import io.lettuce.core.api.StatefulRedisConnection

public interface CloudCache {

    /**
     * The connection to the redis server.
     */
    public val connection: StatefulRedisConnection<String, String>
}
