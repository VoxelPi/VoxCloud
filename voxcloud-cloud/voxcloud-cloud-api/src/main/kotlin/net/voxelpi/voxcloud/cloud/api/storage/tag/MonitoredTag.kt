package net.voxelpi.voxcloud.cloud.api.storage.tag

import io.lettuce.core.api.coroutines
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toSet
import kotlinx.coroutines.launch
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache

@OptIn(DelicateCoroutinesApi::class)
public class MonitoredTag(
    private val cloudCache: CloudCache,
    public val key: String,
    public val unwatchOnDelete: Boolean = true,
) : Tag {

    private val entries: MutableSet<CloudId> = mutableSetOf()

    public var onUpdate: () -> Unit = {}

    public var onDelete: () -> Unit = {}

    private val watcher = cloudCache.watchKey(key) { action ->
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
}
