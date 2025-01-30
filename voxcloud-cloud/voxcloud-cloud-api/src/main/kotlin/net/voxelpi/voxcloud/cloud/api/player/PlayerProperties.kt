package net.voxelpi.voxcloud.cloud.api.player

import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.storage.property.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property
import kotlin.reflect.typeOf

public object PlayerProperties {

    public val MINECRAFT_PROFILE: Property<MinecraftProfile> = Property(Key.key("voxcloud", "player/minecraft_profile"), ObjectPropertyDataType(typeOf<MinecraftProfile>()))

    public val PROXY: Property<CloudId> = Property(Key.key("voxcloud", "player/proxy"), ObjectPropertyDataType(typeOf<CloudId>()))

    public val SERVER: Property<CloudId> = Property(Key.key("voxcloud", "player/server"), ObjectPropertyDataType(typeOf<CloudId>()))
}
