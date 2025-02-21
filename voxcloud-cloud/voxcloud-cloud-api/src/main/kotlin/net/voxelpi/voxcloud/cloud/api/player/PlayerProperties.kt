package net.voxelpi.voxcloud.cloud.api.player

import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.storage.property.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property
import kotlin.reflect.typeOf

public object PlayerProperties {

    public val MINECRAFT_PROFILE: Property<MinecraftProfile> = Property.ephemeral("voxcloud", "player/minecraft_profile", ObjectPropertyDataType(typeOf<MinecraftProfile>()))

    public val PROXY: Property<CloudId> = Property.ephemeral("voxcloud", "player/proxy", ObjectPropertyDataType(typeOf<CloudId>()))

    public val SERVER: Property<CloudId> = Property.ephemeral("voxcloud", "player/server", ObjectPropertyDataType(typeOf<CloudId>()))
}
