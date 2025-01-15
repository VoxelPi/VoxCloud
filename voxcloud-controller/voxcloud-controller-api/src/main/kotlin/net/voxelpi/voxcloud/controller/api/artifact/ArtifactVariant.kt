package net.voxelpi.voxcloud.controller.api.artifact

import java.nio.file.Path

/**
 * An artifact variant.
 * @property artifact The family of the artifact variant.
 * @property version The version of the artifact variant.
 * @property filename The filename of the artifact variant.
 */
@JvmRecord
public data class ArtifactVariant<C : ArtifactConfig>(
    public val artifact: Artifact<C>,
    public val version: String,
    public val filename: String,
) {

    /**
     * Copies the artifact to the given [destination].
     */
    public fun copyTo(destination: Path): Result<Unit> {
        return artifact.source.copyArtifactVariantTo(this, destination)
    }
}
