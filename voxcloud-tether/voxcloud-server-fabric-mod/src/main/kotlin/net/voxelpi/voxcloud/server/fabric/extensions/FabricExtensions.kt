package net.voxelpi.voxcloud.server.fabric.extensions

import com.mojang.authlib.GameProfile
import com.mojang.authlib.properties.Property
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.mclib.api.profile.MinecraftProfileProperty

/**
 * Converts the paper [GameProfile] to a mclib [MinecraftProfile].
 */
fun GameProfile.minecraftProfile(): MinecraftProfile {
    return MinecraftProfile(
        this.id ?: throw IllegalArgumentException("Only complete profiles are supported"),
        this.name ?: throw IllegalArgumentException("Only complete profiles are supported"),
        this.properties.keys().mapNotNull { propertyName ->
            val property = this.properties[propertyName].firstOrNull() ?: return@mapNotNull null
            MinecraftProfileProperty(property.name, property.value, property.signature)
        },
    )
}

/**
 * Converts the mclib [MinecraftProfile] to a minecraft [GameProfile].
 */
fun MinecraftProfile.paperPlayerProfile(): GameProfile {
    val profile = GameProfile(uniqueId, username)
    for (property in properties) {
        profile.properties.put(property.name, Property(property.name, property.value, property.signature))
    }
    return profile
}
