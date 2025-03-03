package net.voxelpi.voxcloud.cloud.user

import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import net.voxelpi.voxcloud.cloud.api.player.CloudPlayerService
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.PropertyMapView
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSetView
import net.voxelpi.voxcloud.cloud.api.user.CloudUser
import net.voxelpi.voxcloud.cloud.api.user.CloudUserService
import net.voxelpi.voxcloud.cloud.api.user.data.CloudUserData
import net.voxelpi.voxcloud.cloud.api.user.data.MutableCloudUserData
import net.voxelpi.voxcloud.cloud.player.AsyncSyncCloudPlayerServiceAdapter
import net.voxelpi.voxcloud.cloud.user.data.CloudUserDataStorage
import java.time.Instant
import java.util.UUID
import kotlin.concurrent.fixedRateTimer

class CloudUserServiceImpl(
    private val playerService: AsyncCloudPlayerService,
    private val userDataStorage: CloudUserDataStorage,
) : CloudUserService {

    constructor(
        playerService: CloudPlayerService,
        userDataStorage: CloudUserDataStorage,
    ) : this(AsyncSyncCloudPlayerServiceAdapter(playerService), userDataStorage)

    private var identityByUUIDCache: MutableMap<UUID, MinecraftIdentity> = mutableMapOf()
    private var identityByNameCache: MutableMap<String, MinecraftIdentity> = mutableMapOf()

    private val identityCacheUpdateTask = fixedRateTimer("identity_cache", daemon = true, initialDelay = 5 * 60 * 1000, period = 5 * 60 * 1000) {
        runBlocking { updateIdentityCache() }
    }

    suspend fun init() {
        updateIdentityCache()
    }

    fun cleanup() {
        identityCacheUpdateTask.cancel()
    }

    private suspend fun updateIdentityCache() {
        val identities = userDataStorage.loadUserIdentities()

        // Update uuid cache.
        identityByUUIDCache.clear()
        identityByUUIDCache.putAll(identities.associateBy(MinecraftIdentity::uniqueId))

        // Update name cache.
        identityByNameCache.clear()
        identityByNameCache.putAll(identities.associateBy(MinecraftIdentity::username))
    }

    override fun userIdentities(): Collection<MinecraftIdentity> {
        val identities = mutableMapOf<UUID, MinecraftIdentity>()
        identities.putAll(identityByUUIDCache)
        identities.putAll(playerService.playerIdentities().associateBy { it.uniqueId })
        return identities.values
    }

    override suspend fun user(uniqueId: UUID): CloudUser? {
        val player = playerService.player(uniqueId)
        if (player != null) {
            return CloudUserImpl(this, player)
        }

        val userData = userDataStorage.load(uniqueId)
        if (userData != null) {
            return CloudUserImpl(this, userData.uniqueId, userData.minecraftProfile.username)
        }

        return null
    }

    override suspend fun user(username: String): CloudUser? {
        val player = playerService.player(username)
        if (player != null) {
            return CloudUserImpl(this, player)
        }

        val userData = userDataStorage.load(username)
        if (userData != null) {
            return CloudUserImpl(this, userData.uniqueId, userData.minecraftProfile.username)
        }

        return null
    }

    override suspend fun users(uniqueIds: Iterable<UUID>): Collection<CloudUser> {
        val users = mutableMapOf<UUID, CloudUser>()
        val missingUsers = uniqueIds.toMutableSet()

        // Collect all online players
        users.putAll(missingUsers.mapNotNull { playerService.player(it)?.user() }.associateBy { it.uniqueId })
        missingUsers.removeAll(users.keys)

        // Load remaining users from the database.
        users.putAll(userDataStorage.load(missingUsers).map { CloudUserImpl(this, it.uniqueId, it.minecraftProfile.username) }.associateBy { it.uniqueId })

        // Return all existing requested users.
        return users.values
    }

    override suspend fun exists(uniqueId: UUID): Boolean {
        return playerService.isOnline(uniqueId) || userDataStorage.exists(uniqueId)
    }

    override suspend fun exists(username: String): Boolean {
        return playerService.isOnline(username) || userDataStorage.exists(username)
    }

    fun isOnline(uniqueId: UUID): Boolean {
        return playerService.isOnline(uniqueId)
    }

    /**
     * Loads the [CloudUserData] of the user with the given [uniqueId].
     * If that user is currently online, their player data is used to create an up-to-date user data object.
     */
    suspend fun userData(uniqueId: UUID): CloudUserData? {
        // CHeck if user is currently online.
        val player = playerService.player(uniqueId)
        if (player != null) {
            return MutableCloudUserData(
                MinecraftProfileSnapshot(player.properties[PlayerProperties.MINECRAFT_PROFILE]!!, Instant.now()),
                player.properties.state(),
                player.tags.state(),
            )
        }

        // Try loading data from the cloud vault.
        val userData = userDataStorage.load(uniqueId)
        if (userData != null) {
            return userData
        }

        // User doesn't exist.
        return null
    }

    /**
     * Loads the property map of the user with the given [uniqueId].
     * If that user is currently online, their player data is used to get the up-to-date properties.
     */
    suspend fun userProperties(uniqueId: UUID): PropertyMapView? {
        // CHeck if user is currently online.
        val player = playerService.player(uniqueId)
        if (player != null) {
            return player.properties.state()
        }

        // Try loading data from the cloud vault.
        val userData = userDataStorage.load(uniqueId)
        if (userData != null) {
            return userData.properties
        }

        // User doesn't exist.
        return null
    }

    /**
     * Loads the tag set of the user with the given [uniqueId].
     * If that user is currently online, their player data is used to get the up-to-date properties.
     */
    suspend fun userTags(uniqueId: UUID): TagSetView? {
        // CHeck if user is currently online.
        val player = playerService.player(uniqueId)
        if (player != null) {
            return player.tags.state()
        }

        // Try loading data from the cloud vault.
        val userData = userDataStorage.load(uniqueId)
        if (userData != null) {
            return userData.tags
        }

        // User doesn't exist.
        return null
    }
}
