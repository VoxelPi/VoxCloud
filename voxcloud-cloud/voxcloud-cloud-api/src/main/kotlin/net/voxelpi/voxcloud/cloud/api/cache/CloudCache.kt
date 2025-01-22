package net.voxelpi.voxcloud.cloud.api.cache

import io.lettuce.core.api.StatefulRedisConnection

public interface CloudCache {

    /**
     * The connection to the redis server.
     */
    public val connection: StatefulRedisConnection<String, String>

    /**
     * Watches for changes to all keys that start with the given [keyPrefix].
     * If a change to such a key happens, [onUpdate] is called with the changed key and the action performed.
     */
    public fun watchKeys(keyPrefix: String, onUpdate: (key: String, action: String) -> Unit)
}
