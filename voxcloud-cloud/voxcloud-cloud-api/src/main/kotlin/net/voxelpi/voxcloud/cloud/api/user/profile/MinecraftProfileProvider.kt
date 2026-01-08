package net.voxelpi.voxcloud.cloud.api.user.profile

import net.kyori.adventure.identity.Identified
import net.kyori.adventure.identity.Identity
import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import java.util.UUID

public interface MinecraftProfileProvider {

    /**
     * Gets the identity of the player with the given [username] using the given [lookupStrategy].
     */
    public suspend fun identity(
        username: String,
        lookupStrategy: LookupStrategy = LookupStrategy.VAULT_MOJANG,
    ): MinecraftIdentity?

    /**
     * Gets the identity of the player with the given [uniqueId] using the given [lookupStrategy].
     */
    public suspend fun identity(
        uniqueId: UUID,
        lookupStrategy: LookupStrategy = LookupStrategy.VAULT_MOJANG,
    ): MinecraftIdentity?

    /**
     * Gets the profile of the player with the given [username] using the given [lookupStrategy].
     */
    public suspend fun profile(
        username: String,
        lookupStrategy: LookupStrategy = LookupStrategy.VAULT_MOJANG,
    ): MinecraftProfileSnapshot?

    /**
     * Gets the profile of the player with the given [uniqueId] using the given [lookupStrategy].
     */
    public suspend fun profile(
        uniqueId: UUID,
        lookupStrategy: LookupStrategy = LookupStrategy.VAULT_MOJANG,
    ): MinecraftProfileSnapshot?

    /**
     * Gets the profile of the player with the given [identity] using the given [lookupStrategy].
     */
    public suspend fun profile(
        identity: Identity,
        lookupStrategy: LookupStrategy = LookupStrategy.VAULT_MOJANG,
    ): MinecraftProfileSnapshot? = profile(identity.uuid(), lookupStrategy)

    /**
     * Gets the profile the given [identified] using the given [lookupStrategy].
     */
    public suspend fun profile(
        identified: Identified,
        lookupStrategy: LookupStrategy = LookupStrategy.VAULT_MOJANG,
    ): MinecraftProfileSnapshot? = profile(identified.identity(), lookupStrategy)

    /**
     * Gets the uniqueId of the player with the given [username].
     */
    public suspend fun uniqueIdFromName(
        username: String,
        lookupStrategy: LookupStrategy = LookupStrategy.VAULT_MOJANG,
    ): UUID?

    /**
     * Cache usage modes.
     */
    public enum class LookupStrategy(public val allowsVault: Boolean, public val allowsMojangApi: Boolean) {
        /**
         * Only use profiles stored in the cloud vault to query the profile.
         */
        VAULT(true, false),

        /**
         * First try to fetch the requested profile from the cloud vault. If no match is found fetch the profile from the Mojang API.
         */
        VAULT_MOJANG(true, true),

        /**
         * Always fetch a new profile from the Mojang API.
         */
        MOJANG(false, true),
    }
}
