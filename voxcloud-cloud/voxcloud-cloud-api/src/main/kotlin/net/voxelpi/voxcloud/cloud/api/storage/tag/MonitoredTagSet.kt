package net.voxelpi.voxcloud.cloud.api.storage.tag

import io.lettuce.core.api.coroutines
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toSet
import kotlinx.coroutines.launch
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.TagSetState

@OptIn(DelicateCoroutinesApi::class)
public class MonitoredTagSet(
    private val cache: CloudCache,
    public val namespace: String,
    public val id: CloudId,
    public val key: String = "$namespace:${id.uniqueId}:tags",
    public val unwatchOnDelete: Boolean = true,
) : TagSet {

    public var onUpdate: () -> Unit = {}

    public var onDelete: () -> Unit = {}

    private val data: MutableSet<Key> = mutableSetOf()

    private val watcher = cache.watchKey(key) { action ->
        when (action) {
            "del", "getdel" -> {
                onDelete.invoke()
                if (unwatchOnDelete) {
                    cleanup()
                }
            }
            else -> {
                GlobalScope.launch(Dispatchers.IO) {
                    load()
                    onUpdate()
                }
            }
        }
    }

    public suspend fun load() {
        data.clear()
        data.addAll(cache.connection.coroutines().smembers(key).map(Key::key).toSet())
    }

    public fun cleanup() {
        watcher.unwatch()
    }

    override val size: Int
        get() = data.size

    public fun containsAll(tags: Collection<Key>): Boolean {
        return data.containsAll(tags)
    }

    override fun contains(tag: Key): Boolean {
        return tag in data
    }

    override fun state(): MutableTagSetState {
        return MutableTagSetState(data.toMutableSet())
    }

    override suspend fun add(tag: Key): Boolean {
        cache.connection.coroutines().sadd("tags:$namespace:$tag", id.qualifier)
        cache.connection.coroutines().sadd(key, tag.asString())
        return data.add(tag)
    }

    override suspend fun remove(tag: Key): Boolean {
        cache.connection.coroutines().srem("tags:$namespace:$tag", id.qualifier)
        cache.connection.coroutines().srem(key, tag.asString())
        return data.remove(tag)
    }

    override suspend fun addAll(tags: Collection<Key>): Int {
        for (tag in tags) {
            cache.connection.coroutines().sadd("tags:$namespace:$tag", id.qualifier)
        }
        val changed = cache.connection.coroutines().sadd(key, *tags.map(Key::asString).toTypedArray())?.toInt() ?: 0
        data.addAll(tags)
        return changed
    }

    override suspend fun removeAll(tags: Collection<Key>): Int {
        for (tag in tags) {
            cache.connection.coroutines().srem("tags:$namespace:$tag", id.qualifier)
        }
        val changed = cache.connection.coroutines().srem(key, *tags.map(Key::asString).toTypedArray())?.toInt() ?: 0
        data.removeAll(tags)
        return changed
    }

    override suspend fun clear() {
        cache.connection.coroutines().smembers(key).collect { tag ->
            cache.connection.coroutines().srem("tags:$namespace:$tag", id.qualifier)
        }
        cache.connection.coroutines().del(key)
        data.clear()
    }

    public companion object {

        public suspend fun create(
            initialData: Set<Key>,
            cache: CloudCache,
            namespace: String,
            id: CloudId,
            key: String = "$namespace:${id.uniqueId}:tags",
            unwatchOnDelete: Boolean = true,
        ): MonitoredTagSet {
            for (tag in initialData) {
                cache.connection.coroutines().sadd("tags:$namespace:$tag", id.qualifier)
            }
            cache.connection.coroutines().sadd(key, *initialData.map(Key::asString).toTypedArray())
            val tagSet = MonitoredTagSet(cache, namespace, id, key, unwatchOnDelete)
            tagSet.load()
            return tagSet
        }

        public suspend fun create(
            initialData: TagSetState,
            cache: CloudCache,
            namespace: String,
            id: CloudId,
            key: String = "$namespace:${id.uniqueId}:tags",
            unwatchOnDelete: Boolean = true,
        ): MonitoredTagSet {
            return create(initialData.data, cache, namespace, id, key, unwatchOnDelete)
        }

        public suspend fun load(
            cache: CloudCache,
            namespace: String,
            id: CloudId,
            key: String = "$namespace:${id.uniqueId}:tags",
            unwatchOnDelete: Boolean = true,
        ): MonitoredTagSet {
            val tagSet = MonitoredTagSet(cache, namespace, id, key, unwatchOnDelete)
            tagSet.load()
            return tagSet
        }

        public fun uninitialized(
            cache: CloudCache,
            namespace: String,
            id: CloudId,
            key: String = "$namespace:${id.uniqueId}:tags",
            unwatchOnDelete: Boolean = true,
        ): MonitoredTagSet {
            val tagSet = MonitoredTagSet(cache, namespace, id, key, unwatchOnDelete)
            return tagSet
        }
    }
}
