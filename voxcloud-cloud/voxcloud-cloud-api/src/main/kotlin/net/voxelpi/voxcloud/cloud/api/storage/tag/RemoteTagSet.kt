package net.voxelpi.voxcloud.cloud.api.storage.tag

import io.lettuce.core.ExperimentalLettuceCoroutinesApi
import io.lettuce.core.api.coroutines
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toSet
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.MutableTagSetState

@OptIn(ExperimentalLettuceCoroutinesApi::class)
public class RemoteTagSet(
    private val cache: CloudCache,
    public val key: String,
) : AsyncTagSet {

    override suspend fun size(): Int {
        return cache.connection.coroutines().scard(key)?.toInt() ?: 0
    }

    override suspend fun contains(tag: Key): Boolean {
        return cache.connection.coroutines().sismember(key, tag.asString()) == true
    }

    override suspend fun state(): MutableTagSetState {
        return MutableTagSetState(cache.connection.coroutines().smembers(key).map(Key::key).toSet().toMutableSet())
    }

    override suspend fun add(tag: Key): Boolean {
        return cache.connection.coroutines().sadd(key, tag.asString()) == 1L
    }

    override suspend fun remove(tag: Key): Boolean {
        return cache.connection.coroutines().srem(key, tag.asString()) == 1L
    }

    override suspend fun addAll(tags: Collection<Key>): Int {
        return cache.connection.coroutines().sadd(key, *tags.map(Key::asString).toTypedArray())?.toInt() ?: 0
    }

    override suspend fun removeAll(tags: Collection<Key>): Int {
        return cache.connection.coroutines().srem(key, *tags.map(Key::asString).toTypedArray())?.toInt() ?: 0
    }

    override suspend fun clear() {
        cache.connection.coroutines().del(key)
    }
}
