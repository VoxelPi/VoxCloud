package net.voxelpi.voxcloud.cloud.cache

import net.voxelpi.voxcloud.cloud.api.cache.CloudCacheKeyWatcher
import java.util.UUID

sealed interface RedisCloudCacheKeyWatcher : CloudCacheKeyWatcher {

    val uniqueId: UUID

    class Single(
        override val cache: RedisCloudCache,
        override val key: String,
    ) : RedisCloudCacheKeyWatcher, CloudCacheKeyWatcher.Single {

        override val uniqueId: UUID = UUID.randomUUID()

        override var active: Boolean = true
            private set

        override fun unwatch() {
            cache.unwatchKey(uniqueId)
            active = false
        }
    }

    class Prefixed(
        override val cache: RedisCloudCache,
        override val keyPrefix: String,
    ) : RedisCloudCacheKeyWatcher, CloudCacheKeyWatcher.Prefixed {

        override val uniqueId: UUID = UUID.randomUUID()

        override var active: Boolean = true
            private set

        override fun unwatch() {
            cache.unwatchKeyPrefix(uniqueId)
            active = false
        }
    }
}
