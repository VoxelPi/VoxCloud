package net.voxelpi.voxcloud.cloud.user

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayer
import net.voxelpi.voxcloud.cloud.api.player.AsyncCloudPlayerService
import net.voxelpi.voxcloud.cloud.api.user.AsyncCloudUser
import net.voxelpi.voxcloud.cloud.api.user.AsyncCloudUserService
import net.voxelpi.voxcloud.cloud.api.user.profile.MinecraftProfileProvider
import net.voxelpi.voxcloud.cloud.api.user.state.CloudUserState
import net.voxelpi.voxcloud.cloud.api.vault.CloudVault
import net.voxelpi.voxcloud.cloud.user.storage.CloudUserDataStorage
import java.util.UUID
import kotlin.concurrent.fixedRateTimer

class AsyncCloudUserServiceImpl(
    vault: CloudVault,
    private val playerService: AsyncCloudPlayerService,
    private val minecraftProfileProvider: MinecraftProfileProvider,
) : AsyncCloudUserService {

    val dataStorage: CloudUserDataStorage = CloudUserDataStorage(vault)

    private var identityByUUIDCache: MutableMap<UUID, MinecraftIdentity> = mutableMapOf()
    private var identityByNameCache: MutableMap<String, MinecraftIdentity> = mutableMapOf()

    private val identityCacheUpdateTask = fixedRateTimer("identity_cache", daemon = true, initialDelay = 5 * 60 * 1000, period = 5 * 60 * 1000) {
        runBlocking { updateIdentityCache() }
    }

    suspend fun init() {
        dataStorage.init()
        updateIdentityCache()
    }

    fun cleanup() {
        identityCacheUpdateTask.cancel()
    }

    private suspend fun updateIdentityCache() {
        val identities = dataStorage.loadUserIdentities()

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

    override suspend fun exists(uniqueId: UUID): Boolean {
        return playerService.isOnline(uniqueId) || dataStorage.exists(uniqueId)
    }

    override suspend fun exists(username: String): Boolean {
        return playerService.isOnline(username) || dataStorage.exists(username)
    }

    override suspend fun user(uniqueId: UUID): AsyncCloudUser? {
        // Check if a user with the given unique id actually exists.
        if (!exists(uniqueId)) {
            return null
        }

        // Get the identity of the user.
        val identity = minecraftProfileProvider.identity(uniqueId)
            ?: throw IllegalStateException("Missing minecraft profile for user $uniqueId")

        // Create a user wrapper.
        return AsyncCloudUserImpl(playerService, dataStorage, identity)
    }

    override suspend fun user(username: String): AsyncCloudUser? {
        // Check if a user with the given unique id actually exists.
        if (!exists(username)) {
            return null
        }

        // Get the identity of the user.
        val identity = minecraftProfileProvider.identity(username)
            ?: throw IllegalStateException("Missing minecraft profile for user $username")

        // Create a user wrapper.
        return AsyncCloudUserImpl(playerService, dataStorage, identity)
    }

    override suspend fun users(uniqueIds: Iterable<UUID>): Collection<AsyncCloudUser> {
        return uniqueIds.mapNotNull { user(it) }
    }

    override suspend fun userState(uniqueId: UUID): CloudUserState? {
        // If the player is currently online, return the players user state.
        playerService.player(uniqueId)?.let { return it.userState() }

        // Try loading data from the cloud vault.
        return dataStorage.load(uniqueId)
    }

    override suspend fun userState(username: String): CloudUserState? {
        // If the player is currently online, return the players user state.
        playerService.player(username)?.let { return it.userState() }

        // Try loading data from the cloud vault.
        return dataStorage.loadFromUsername(username)
    }

    override suspend fun userState(discordId: Long): CloudUserState? {
        // Try loading data from the cloud vault.
        val userState = dataStorage.loadFromDiscordId(discordId) ?: return null

        // Check if the player is currently online, if yes return the players online state.
        playerService.player(userState)?.let { return it.userState() }

        // Otherwise return the already fetched user state.
        return userState
    }

    override suspend fun userStates(uniqueIds: Collection<UUID>): Map<UUID, CloudUserState> {
        // Use online player states if available.
        val requested = uniqueIds.toMutableSet()
        val users = onlinePlayerUserStates(requested.mapNotNull { playerService.player(it) })
        requested.removeAll(users.keys)

        // Load remaining users from the vault.
        if (requested.isNotEmpty()) {
            dataStorage.loadMultiple(requested).associateByTo(users) { it.uniqueId }
        }

        // Return all existing requested users.
        return users
    }

    override suspend fun userStates(): Map<UUID, CloudUserState> {
        // Use online player states if available.
        val users = onlinePlayerUserStates(playerService.players())

        // Load remaining users from the vault.
        dataStorage.loadAllExcept(users.keys).associateByTo(users) { it.uniqueId }

        // Return all existing requested users.
        return users
    }

    private suspend fun onlinePlayerUserStates(
        players: Collection<AsyncCloudPlayer>,
    ): MutableMap<UUID, CloudUserState> = coroutineScope {
        val permits = Semaphore(32)
        players.map { player ->
            async { permits.withPermit { player.userState() } }
        }.awaitAll().associateByTo(mutableMapOf()) { it.uniqueId }
    }
}
