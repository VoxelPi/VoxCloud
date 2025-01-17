package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform

/**
 * An artifact.
 * @property id The id of the artifact.
 * @property source The source of the artifact.
 * @property config The configuration of the artifact for the source.
 * @property platform The platform of the artifact.
 */
@JvmRecord
public data class Artifact<C : ArtifactConfig>(
    public val id: String,
    public val platform: InstancePlatform,
    public val source: ArtifactSource<C>,
    public val config: C,
    public val versionTags: Map<String, String>,
) {

    /**
     * Returns the variant of the artifact for the given [version].
     */
    public fun variant(version: String): ArtifactVariant<C>? {
        if (version.startsWith("#")) {
            val tag = versionTags[version.substring(1)] ?: return null
            return source.artifactVariant(this, tag)
        }
        return source.artifactVariant(this, version)
    }

    /**
     * Fetches the latest information about the artifact.
     */
    public suspend fun fetch() {
        source.fetch(this)
    }

    /**
     * Installs the given version of the artifact.
     */
    public suspend fun installVariant(version: String, experimental: Boolean = false): ArtifactVariant<C>? {
        return source.installArtifactVariant(this, version, experimental)
    }

    /**
     * Returns all available versions of the artifact.
     */
    public fun availableVersions(): Collection<String> {
        return source.availableVersions(this)
    }
}
