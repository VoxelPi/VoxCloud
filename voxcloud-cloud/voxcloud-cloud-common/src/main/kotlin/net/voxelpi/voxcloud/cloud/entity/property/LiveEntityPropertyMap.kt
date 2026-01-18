package net.voxelpi.voxcloud.cloud.entity.property

import com.google.gson.JsonElement
import io.lettuce.core.api.coroutines
import io.lettuce.core.json.JsonPath
import net.kyori.adventure.key.Key
import net.voxelpi.event.post
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.cache.gsonSet
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.event.CloudEntityStateEvents
import net.voxelpi.voxcloud.cloud.api.entity.property.PropertyMap
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapSnapshot
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.link.CloudLink
import net.voxelpi.voxcloud.cloud.entity.CloudEntityServiceImpl
import net.voxelpi.voxcloud.cloud.entity.LiveCloudEntity
import net.voxelpi.voxcloud.cloud.link.protocol.cloudbound.entity.property.CloudBoundEntityPropertyMapApplyPatchPacket
import net.voxelpi.voxcloud.cloud.util.VoxCloudImplConstants

class LiveEntityPropertyMap private constructor(
    cache: CloudCache,
    link: CloudLink,
    entityService: CloudEntityServiceImpl,
    category: CloudEntityCategory,
    id: CloudId,
    initial: PropertyMapSnapshot,
) : AbstractEntityPropertyMap(cache, link, entityService, category, id), PropertyMap {

    lateinit var entity: LiveCloudEntity
    private val liveState: MutablePropertyMapState = initial.state.mutableCopy()
    private var liveVersion: Long = initial.version

    override val size: Int
        get() = liveState.size

    override fun contains(key: Key): Boolean {
        return key in liveState
    }

    override fun <T> get(property: Property<T>): T? {
        return liveState[property]
    }

    override fun state(): MutablePropertyMapState {
        return liveState.mutableCopy()
    }

    override suspend fun modify(action: MutablePropertyMapPatch.() -> Unit) {
        val before = liveState.mutableCopy()

        // Modify cache data.
        val (result, patch) = cacheModifyProperties(action)

        // Modify live data.
        liveState.data.clear()
        liveState.data.putAll(result.state.data)
        liveVersion = result.version

        // Send event to node.
        entity.eventScope.post(CloudEntityStateEvents.PropertyMapUpdate(entity, before, liveState.mutableCopy()))

        // Send event to cloud.
        linkModifyProperties(patch, result.version)
    }

    override suspend fun <T> set(property: Property<T>, value: T) {
        modify { this[property] = value }
    }

    override suspend fun remove(property: Key) {
        modify { remove(property) }
    }

    suspend fun refreshFromCache(): Result<Unit> = runCatching {
        val before = liveState.mutableCopy()

        var previousVersion: Long
        var version = cacheQueryVersion()
        var entries: Map<Key, JsonElement>

        var i = 0
        while (true) {
            previousVersion = version
            entries = cacheQueryState().data
            version = cacheQueryVersion()
            if (version == previousVersion) {
                break
            }

            i += 1
            if (i >= VoxCloudImplConstants.MAX_CACHE_WRITE_TRIES) {
                throw IllegalStateException("Too many updates for cache refresh of ${category.id} entity $id property map. (Failed after $i tries)")
            }
        }

        // Modify live data.
        liveState.data.clear()
        liveState.data.putAll(entries)
        liveVersion = version

        // Send event to node.
        entity.eventScope.post(CloudEntityStateEvents.PropertyMapUpdate(entity, before, liveState.mutableCopy()))
    }

    suspend fun handlePacket(packet: CloudBoundEntityPropertyMapApplyPatchPacket) {
        if (packet.version == liveVersion + 1) {
            liveState.data.keys.removeAll(packet.patchRemovedKeys)
            liveState.data.putAll(packet.patchData)
            liveVersion = packet.version
        } else {
            refreshFromCache()
        }
    }

    companion object {

        /**
         * Creates a new property map and initializes with the provided [initialState].
         * Returns a failure if property map already exists for an entity with the given [id] in the given [category].
         */
        suspend fun create(
            cache: CloudCache,
            link: CloudLink,
            entityService: CloudEntityServiceImpl,
            category: CloudEntityCategory,
            id: CloudId,
            initialState: PropertyMapState,
        ): Result<LiveEntityPropertyMap> = runCatching {
            val commands = cache.connection.coroutines()
            val mapKey = propertyMapKey(category, id)

            // Check if a property map already exists for that entity.
            if ((commands.exists("$mapKey:version") ?: 0L) != 0L) {
                throw IllegalStateException("A property map already exists for the entity $id of category ${category.id}")
            }

            // Write data to cache.
            commands.gsonSet("$mapKey:entries", JsonPath.ROOT_PATH, initialState.toJson())
            commands.set("$mapKey:version", "0")

            // Create and return the live entity property map.
            val snapshot = PropertyMapSnapshot(initialState, 0)
            LiveEntityPropertyMap(cache, link, entityService, category, id, snapshot)
        }

        /**
         * Loads an existing property map.
         * The caller needs to call refreshFromCache before using the tag set!
         */
        fun load(
            cache: CloudCache,
            link: CloudLink,
            entityService: CloudEntityServiceImpl,
            category: CloudEntityCategory,
            id: CloudId,
        ): Result<LiveEntityPropertyMap> = runCatching {
            val snapshot = PropertyMapSnapshot(MutablePropertyMapState(), -1)
            LiveEntityPropertyMap(cache, link, entityService, category, id, snapshot)
        }
    }
}
