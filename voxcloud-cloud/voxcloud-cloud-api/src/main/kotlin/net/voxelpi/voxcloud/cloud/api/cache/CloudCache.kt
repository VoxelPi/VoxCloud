package net.voxelpi.voxcloud.cloud.api.cache

import io.lettuce.core.api.StatefulRedisConnection

public interface CloudCache {

    /**
     * The connection to the redis server.
     */
    public val connection: StatefulRedisConnection<String, String>

    /**
     * Watches for changes to the given [key] in the cache.
     * If a change to the key happens, [onUpdate] is called with the action performed.
     */
    public fun watchKey(key: String, onUpdate: (action: String) -> Unit): CloudCacheKeyWatcher.Single

    /**
     * Removes all watchers for the given [key].
     */
    public fun unwatchKey(key: String)

    /**
     * Watches for changes to all keys that start with the given [keyPrefix] in the cache.
     * If a change to such a key happens, [onUpdate] is called with the changed key and the action performed.
     */
    public fun watchKeyPrefix(keyPrefix: String, onUpdate: (key: String, action: String) -> Unit): CloudCacheKeyWatcher.Prefixed

    /**
     * Removes all watcher for the given [keyPrefix].
     */
    public fun unwatchKeyPrefix(keyPrefix: String)
}
