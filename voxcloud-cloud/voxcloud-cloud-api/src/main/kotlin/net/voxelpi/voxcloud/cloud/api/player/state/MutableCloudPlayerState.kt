package net.voxelpi.voxcloud.cloud.api.player.state

import net.voxelpi.mclib.api.profile.MinecraftIdentity
import net.voxelpi.mclib.api.profile.MinecraftProfile
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.state.MutableCloudEntityState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.api.user.state.CloudUserState
import net.voxelpi.voxcloud.cloud.api.user.state.MutableCloudUserState
import java.time.Duration
import java.time.Instant

public data class MutableCloudPlayerState(
    override val entity: MutableCloudEntityState,
) : CloudPlayerState {

    override val properties: MutablePropertyMapState
        get() = entity.properties

    override val tags: MutableTagSetState
        get() = entity.tags

    override val minecraftIdentity: MinecraftIdentity
        get() = MinecraftIdentity(id.uniqueId, id.name)

    override val minecraftProfile: MinecraftProfile
        get() = properties[PlayerProperties.MINECRAFT_PROFILE] ?: throw IllegalStateException("Player is missing profile property")

    override val proxyId: CloudId
        get() = properties[PlayerProperties.PROXY] ?: throw IllegalStateException("Player is missing proxy property")

    override val serverId: CloudId?
        get() = properties[PlayerProperties.SERVER]

    override fun playTime(): Duration {
        val previousPlaytime = properties[PlayerProperties.PREVIOUS_PLAY_TIME] ?: 0L
        val session = properties[PlayerProperties.SESSION] ?: throw IllegalStateException("Player is missing session property")
        return Duration.ofSeconds(previousPlaytime) + session.duration
    }

    override fun firstOnline(): Instant {
        return properties[PlayerProperties.FIRST_ONLINE]?.let(Instant::ofEpochSecond)
            ?: throw IllegalStateException("Player is missing first online property")
    }

    override fun playerState(): CloudPlayerState {
        return MutableCloudPlayerState(entity.mutableCopy())
    }

    override fun userState(): CloudUserState {
        // Create the user states property map.
        val properties = properties.mutableCopy().apply {
            // Remove all ephemeral properties.
            data.keys.removeAll { it.value().startsWith("temp/") }
        }

        // Create the user states tag set.
        val tags = tags.mutableCopy().apply {
            // Remove all ephemeral tags.
            data.removeAll { it.value().startsWith("temp/") }
        }

        // Create the user state.
        return MutableCloudUserState(
            MutableCloudEntityState(id, category, properties, tags),
            minecraftProfileSnapshot()
        )
    }
}
