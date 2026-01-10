package net.voxelpi.voxcloud.cloud.user

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategories
import net.voxelpi.voxcloud.cloud.api.entity.CloudEntityCategory
import net.voxelpi.voxcloud.cloud.api.entity.property.AsyncPropertyMap
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapPatch
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.state.CloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.tag.AsyncTagSet
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import net.voxelpi.voxcloud.cloud.user.storage.CloudUserDataStorage

class AsyncCloudUserEntity(
    override val id: CloudId,
    private val playerService: AsyncCloudPlayerService,
    private val userDataStorage: CloudUserDataStorage,
) : AsyncCloudEntity {

    override val category: CloudEntityCategory
        get() = CloudEntityCategories.PLAYER

    override val properties: AsyncCloudUserPropertyMap = AsyncCloudUserPropertyMap(this)

    override val tags: AsyncCloudUserTagSet = AsyncCloudUserTagSet(this)

    override suspend fun entityState(): CloudEntityState {
        // If the user is currently online, get the users player state and return that.
        playerService.player(id.uniqueId)?.let { return it.userState().entity }

        // Otherwise lookup the state in the vault.
        // This wrapper can only be created for existing players, so that data must exist.
        return userDataStorage.load(id.uniqueId)?.entity
            ?: throw IllegalStateException("Missing user vault state for existing user")
    }

    class AsyncCloudUserPropertyMap(
        private val entity: AsyncCloudUserEntity,
    ) : AsyncPropertyMap {

        override suspend fun contains(key: Key): Boolean {
            return key in entity.entityState().properties
        }

        override suspend fun <T> get(property: Property<T>): T? {
            return entity.entityState().properties[property]
        }

        override suspend fun state(): PropertyMapState {
            return entity.entityState().properties
        }

        override suspend fun modify(action: MutablePropertyMapPatch.() -> Unit) {
            // If the user is currently online, modify the players properties directly.
            entity.playerService.player(entity.id.uniqueId)?.let { player ->
                player.properties.modify(action)
                return
            }

            // Otherwise modify the state in the vault.
            // This wrapper can only be created for existing players, so that data must exist.
            val state = entity.userDataStorage.load(entity.id.uniqueId)?.entity?.mutableCopy()
                ?: throw IllegalStateException("Missing user vault state for existing user")
            state.properties.applyPatch(action)
            entity.userDataStorage.save(state)
        }

        override suspend fun <T> set(property: Property<T>, value: T) {
            modify {
                this[property] = value
            }
        }

        override suspend fun remove(property: Key) {
            modify {
                remove(property)
            }
        }
    }

    class AsyncCloudUserTagSet(
        private val entity: AsyncCloudUserEntity,
    ) : AsyncTagSet {

        override suspend fun size(): Int {
            return entity.tags.size()
        }

        override suspend fun contains(tag: Key): Boolean {
            return tag in entity.tags
        }

        override suspend fun state(): TagSetState {
            return entity.entityState().tags
        }

        override suspend fun add(tag: Key): Boolean {
            // If the user is currently online, modify the players properties directly.
            entity.playerService.player(entity.id.uniqueId)?.let { player ->
                return player.tags.add(tag)
            }

            // Otherwise modify the state in the vault.
            // This wrapper can only be created for existing players, so that data must exist.
            val state = entity.userDataStorage.load(entity.id.uniqueId)?.entity?.mutableCopy()
                ?: throw IllegalStateException("Missing user vault state for existing user")
            val result = state.tags.add(tag)
            entity.userDataStorage.save(state)
            return result
        }

        override suspend fun remove(tag: Key): Boolean {
            // If the user is currently online, modify the players properties directly.
            entity.playerService.player(entity.id.uniqueId)?.let { player ->
                return player.tags.remove(tag)
            }

            // Otherwise modify the state in the vault.
            // This wrapper can only be created for existing players, so that data must exist.
            val state = entity.userDataStorage.load(entity.id.uniqueId)?.entity?.mutableCopy()
                ?: throw IllegalStateException("Missing user vault state for existing user")
            val result = state.tags.remove(tag)
            entity.userDataStorage.save(state)
            return result
        }

        override suspend fun addAll(tags: Collection<Key>): Int {
            // If the user is currently online, modify the players properties directly.
            entity.playerService.player(entity.id.uniqueId)?.let { player ->
                return player.tags.addAll(tags)
            }

            // Otherwise modify the state in the vault.
            // This wrapper can only be created for existing players, so that data must exist.
            val state = entity.userDataStorage.load(entity.id.uniqueId)?.entity?.mutableCopy()
                ?: throw IllegalStateException("Missing user vault state for existing user")
            val result = state.tags.addAll(tags)
            entity.userDataStorage.save(state)
            return result
        }

        override suspend fun removeAll(tags: Collection<Key>): Int {
            // If the user is currently online, modify the players properties directly.
            entity.playerService.player(entity.id.uniqueId)?.let { player ->
                return player.tags.removeAll(tags)
            }

            // Otherwise modify the state in the vault.
            // This wrapper can only be created for existing players, so that data must exist.
            val state = entity.userDataStorage.load(entity.id.uniqueId)?.entity?.mutableCopy()
                ?: throw IllegalStateException("Missing user vault state for existing user")
            val result = state.tags.removeAll(tags)
            entity.userDataStorage.save(state)
            return result
        }

        override suspend fun clear(): Set<Key> {
            // If the user is currently online, modify the players properties directly.
            entity.playerService.player(entity.id.uniqueId)?.let { player ->
                return player.tags.clear()
            }

            // Otherwise modify the state in the vault.
            // This wrapper can only be created for existing players, so that data must exist.
            val state = entity.userDataStorage.load(entity.id.uniqueId)?.entity?.mutableCopy()
                ?: throw IllegalStateException("Missing user vault state for existing user")
            val previousTags = state.tags.data.toMutableSet()
            state.tags.clear()
            entity.userDataStorage.save(state)
            return previousTags
        }
    }
}
