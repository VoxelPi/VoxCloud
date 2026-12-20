package net.voxelpi.voxcloud.controller.artifact

import com.google.gson.Gson
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDeployment
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.artifact.catalog.ArtifactCatalogImpl
import net.voxelpi.voxcloud.controller.artifact.repository.ArtifactRepositoryImpl
import net.voxelpi.voxcloud.controller.artifact.tags.ArtifactTagListImpl
import java.nio.file.Path
import kotlin.io.path.createLinkPointingTo
import kotlin.io.path.createParentDirectories
import kotlin.io.path.deleteIfExists
import kotlin.io.path.div
import kotlin.io.path.isDirectory
import kotlin.io.path.name

class ArtifactImpl<D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, out S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion>(
    override val id: String,
    override val source: S,
    override val catalog: ArtifactCatalogImpl<D, F, M, S, V>,
    override val repository: ArtifactRepositoryImpl<D, F, M, S, V>,
    override val tags: ArtifactTagListImpl<D, F, M, S, V>,
    val dataDirectory: Path,
) : Artifact<D, F, M, S, V> {

    override fun newestKnownVersion(filter: F): V? {
        return source.selectNewerVersionOrNull(
            catalog.state,
            catalog.newestVersion(filter),
            repository.newestVersion(filter),
        )
    }

    override fun deployArtifactAt(tagId: String, destination: Path): Result<ArtifactDeployment> = runCatching {
        val tag = tags[tagId]
            ?: throw IllegalArgumentException("Unknown tag '${tagId}' for artifact ${id}.")

        // Check if the version is actually installed.
        if (tag.version !in repository) {
            throw IllegalArgumentException("The version ${tag.version} of artifact ${id} is not installed.")
        }

        val sourceFile = repository.installationFile(tag.version)
        val destinationFile = if (destination.isDirectory()) {
            destination / sourceFile.name
        } else {
            destination
        }

        // Copy the file.
        destinationFile.createParentDirectories()
        destinationFile.deleteIfExists()
        destinationFile.createLinkPointingTo(sourceFile)

        ArtifactDeployment(
            id,
            tagId,
            tag.version,
            destinationFile,
        )
    }

    companion {

        suspend fun <C : ArtifactConfig, D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> create(
            id: String,
            source: S,
            definition: ArtifactDefinition<C>,
            dataDirectory: Path,
            gson: Gson,
        ): Result<ArtifactImpl<D, F, M, ArtifactConfiguredSource<C, D, F, M, S, V>, V>> = runCatching {
            // Configure the artifact source.
            val configuredSource = ArtifactConfiguredSource(source, definition.config, id)

            // Load the artifacts catalog.
            val catalog = ArtifactCatalogImpl.load(
                configuredSource,
                dataDirectory,
                gson,
            ).getOrElse {
                throw IllegalStateException("Failed to load the artifacts catalog", it)
            }

            // Load the artifact repository.
            val repository = ArtifactRepositoryImpl.load(
                configuredSource,
                catalog,
                dataDirectory,
                gson,
            ).getOrElse {
                throw IllegalStateException("Failed to load the artifacts repository", it)
            }

            // Load the artifact tag list.
            val tags = ArtifactTagListImpl.load(
                configuredSource,
                catalog,
                repository,
                dataDirectory,
                gson,
            ).getOrElse {
                throw IllegalStateException("Failed to load the artifacts tags", it)
            }

            // Construct and return the artifact.
            return@runCatching ArtifactImpl(id, configuredSource, catalog, repository, tags, dataDirectory)
        }
    }
}
