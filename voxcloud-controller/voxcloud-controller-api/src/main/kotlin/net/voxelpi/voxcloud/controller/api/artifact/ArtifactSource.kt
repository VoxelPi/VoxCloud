package net.voxelpi.voxcloud.controller.api.artifact

import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.reflect.KClass

/**
 * A source that provides artifacts.
 * @property id The id of the source.
 * @property configClass The artifact configuration config class.
 * @property dataDirectory The directory where the source stores its data.
 */
public abstract class ArtifactSource<C : ArtifactConfig>(
    public val id: String,
    public val configClass: KClass<C>,
    public val dataDirectory: Path,
) {

    init {
        dataDirectory.createDirectories()
    }

    public open fun init() {}

    public abstract suspend fun fetch(artifact: Artifact<C>)

    public abstract fun availableVersions(artifact: Artifact<C>): List<String>

    public abstract suspend fun installArtifactVariant(artifact: Artifact<C>, version: String, experimental: Boolean = false): ArtifactVariant<C>

    public abstract fun artifactVariant(artifact: Artifact<C>, version: String): ArtifactVariant<C>?

    public abstract fun copyArtifactVariantTo(artifactVariant: ArtifactVariant<C>, destination: Path): Result<Unit>
}
