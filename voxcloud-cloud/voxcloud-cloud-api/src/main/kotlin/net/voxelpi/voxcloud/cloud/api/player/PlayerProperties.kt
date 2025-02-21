package net.voxelpi.voxcloud.cloud.api.player

import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.storage.property.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSession
import kotlin.reflect.typeOf

/**
 * Properties of a cloud player.
 */
public object PlayerProperties {

    /**
     * The session of the given player.
     */
    public val SESSION: Property<CloudUserSession.Active> = Property.ephemeral("voxcloud", "player/session", ObjectPropertyDataType(typeOf<CloudUserSession.Active>()))

    /**
     * The [MinecraftProfile] of the given player.
     */
    public val MINECRAFT_PROFILE: Property<MinecraftProfile> = Property.ephemeral("voxcloud", "player/minecraft_profile", ObjectPropertyDataType(typeOf<MinecraftProfile>()))

    /**
     * The id of the proxy the player is currently on.
     */
    public val PROXY: Property<CloudId> = Property.ephemeral("voxcloud", "player/proxy", ObjectPropertyDataType(typeOf<CloudId>()))

    /**
     * The id of the server the player is currently on.
     */
    public val SERVER: Property<CloudId> = Property.ephemeral("voxcloud", "player/server", ObjectPropertyDataType(typeOf<CloudId>()))
}
