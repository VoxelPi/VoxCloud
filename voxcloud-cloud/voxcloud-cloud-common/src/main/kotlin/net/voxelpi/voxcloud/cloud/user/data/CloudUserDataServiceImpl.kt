package net.voxelpi.voxcloud.cloud.user.data

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.voxcloud.cloud.api.user.data.CloudUserData
import net.voxelpi.voxcloud.cloud.api.user.data.CloudUserDataService
import java.util.UUID

class CloudUserDataServiceImpl(
    private val userDataStorage: CloudUserDataStorage,
) : CloudUserDataService {

    private var identityByUUIDCache: MutableMap<UUID, MinecraftIdentity> = mutableMapOf()
    private var identityByNameCache: MutableMap<String, MinecraftIdentity> = mutableMapOf()

    suspend fun updateIdentityCache() {
        val identities = userDataStorage.loadUserIdentities()

        // Update uuid cache.
        identityByUUIDCache.clear()
        identityByUUIDCache.putAll(identities.associateBy(MinecraftIdentity::uniqueId))

        // Update name cache.
        identityByNameCache.clear()
        identityByNameCache.putAll(identities.associateBy(MinecraftIdentity::username))
    }

    override suspend fun exists(uniqueId: UUID): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun load(uniqueId: UUID): CloudUserData? {
        TODO("Not yet implemented")
    }

    override suspend fun load(uniqueIds: Collection<UUID>): List<CloudUserData> {
        TODO("Not yet implemented")
    }

    override suspend fun load(username: String): CloudUserData? {
        TODO("Not yet implemented")
    }

    override suspend fun save(userData: CloudUserData) {
        TODO("Not yet implemented")
    }
}
