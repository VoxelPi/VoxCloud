package net.voxelpi.voxcloud.cloud.api.cache

/**
 * An object that watched the state of a key in the cache.
 */
public interface CloudCacheKeyWatcher {
    /**
     * The cache in which a key is watched.
     */
    public val cache: CloudCache

    /**
     * If the watcher is currently active.
     */
    public val active: Boolean

    /**
     * Stops watching the key.
     */
    public fun unwatch()

    /**
     * A watcher of a single specific key.
     */
    public interface Single : CloudCacheKeyWatcher {

        /**
         * The watched key.
         */
        public val key: String
    }

    /**
     * A watcher of all keys that start with a specific prefix.
     */
    public interface Prefixed : CloudCacheKeyWatcher {

        /**
         * The watched key prefix.
         */
        public val keyPrefix: String
    }
}
