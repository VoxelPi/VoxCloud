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

@OptIn(DelicateCoroutinesApi::class)
public class MonitoredTag(
    private val cloudCache: CloudCache,
    public val namespace: String,
    public override val id: Key,
    public val key: String = "tags:$namespace:$id",
    public val unwatchOnDelete: Boolean = true,
) : Tag {

    private val entries: MutableSet<CloudId> = mutableSetOf()

    public var onUpdate: (entries: Set<CloudId>, previousEntries: Set<CloudId>) -> Unit = { _, _ -> }

    public var onDelete: (previousEntries: Set<CloudId>) -> Unit = {}

    private val watcher = cloudCache.watchKey(key) { action ->
        when (action) {
            "del", "getdel" -> {
                onDelete.invoke(entries.toSet())
                if (unwatchOnDelete) {
                    entries.clear()
                    cleanup()
                }
            }
            else -> {
                GlobalScope.launch(Dispatchers.IO) {
                    val previousEntries = entries.toSet()
                    load()
                    onUpdate(entries, previousEntries)
                }
            }
        }
    }

    public suspend fun load() {
        entries.clear()
        entries.addAll(cloudCache.connection.coroutines().smembers(key).map(CloudId::fromQualifier).toSet())
    }

    public fun cleanup() {
        watcher.unwatch()
    }

    override fun entries(): Set<CloudId> {
        return entries
    }

    override val size: Int
        get() = entries.size

    override fun contains(cloudId: CloudId): Boolean {
        return cloudId in entries
    }

    public companion object {

        public suspend fun load(
            cache: CloudCache,
            namespace: String,
            id: Key,
            key: String = "tags:$namespace:$id",
            unwatchOnDelete: Boolean = true,
        ): MonitoredTag {
            val tag = MonitoredTag(cache, namespace, id, key, unwatchOnDelete)
            tag.load()
            return tag
        }

        public fun uninitialized(
            cache: CloudCache,
            namespace: String,
            id: Key,
            key: String = "tags:$namespace:$id",
            unwatchOnDelete: Boolean = true,
        ): MonitoredTag {
            val tag = MonitoredTag(cache, namespace, id, key, unwatchOnDelete)
            return tag
        }
    }
}
