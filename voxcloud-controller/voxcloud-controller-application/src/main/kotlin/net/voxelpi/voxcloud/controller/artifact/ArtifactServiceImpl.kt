package net.voxelpi.voxcloud.controller.artifact

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.serialization.gson.InstancePlatformSerializer
import net.voxelpi.voxcloud.cloud.api.serialization.gson.InstantSerializer
import net.voxelpi.voxcloud.cloud.api.serialization.gson.PathSerializer
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDescriptor
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactService
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactData
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactDataSnapshot
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion
import net.voxelpi.voxcloud.controller.artifact.source.fabric.FabricArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.fill.FillArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.modrinth.ModrinthArtifactSource
import java.nio.file.Path
import java.time.Instant
import kotlin.io.path.absolute
import kotlin.io.path.bufferedReader
import kotlin.io.path.createDirectories
import kotlin.io.path.createLinkPointingTo
import kotlin.io.path.createParentDirectories
import kotlin.io.path.deleteIfExists
import kotlin.io.path.div
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.notExists
import kotlin.io.path.writeText
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.full.isSubclassOf

class ArtifactServiceImpl(
    val configDirectory: Path,
    val dataDirectory: Path,
) : ArtifactService {

    private val gson = GsonBuilder().apply {
        registerTypeAdapter(InstancePlatform::class.java, InstancePlatformSerializer)
        registerTypeAdapter(Instant::class.java, InstantSerializer)
        registerTypeHierarchyAdapter(Path::class.java, PathSerializer)
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        setPrettyPrinting()
    }.create()

    private val _sources = mutableMapOf<String, ArtifactSource<*, *, *, *, *>>()
    override val sources: Map<String, ArtifactSource<*, *, *, *, *>>
        get() = _sources

    private val _artifacts = mutableMapOf<String, ArtifactImpl<*, *, *, *, *, *>>()
    override val artifacts: Map<String, ArtifactImpl<*, *, *, *, *, *>>
        get() = _artifacts

    init {
        // Register artifact sources.
        registerArtifactSource(FabricArtifactSource)
        registerArtifactSource(FillArtifactSource)
        registerArtifactSource(LocalArtifactSource)
        registerArtifactSource(ModrinthArtifactSource)
    }

    suspend fun load() {
        for (file in configDirectory.listDirectoryEntries("*.json")) {
            val info = try {
                gson.fromJson(file.bufferedReader(), ArtifactInfo::class.java)
            } catch (exception: RuntimeException) {
                logger.error(exception) { "Unable to parse artifact definition '${file.absolute().normalize()}'" }
                continue
            }

            // Get the source for the artifact.
            val source = sources[info.source] ?: run {
                logger.error { "Unknown artifact source '${info.source}' for artifact '${info.id}'" }
                continue
            }

            // Create the data directory of the artifact.
            val artifactDataDirectory = artifactDataDirectory(info.id)
            if (artifactDataDirectory.notExists()) {
                artifactDataDirectory.createDirectories()
            }
            val artifactRepositoryDirectory = artifactRepositoryDirectory(info.id)
            if (artifactRepositoryDirectory.notExists()) {
                artifactRepositoryDirectory.createDirectories()
            }

            val definition = try {
                gson.fromJson(file.bufferedReader(), source.definitionTypeToken)
            } catch (exception: RuntimeException) {
                logger.error(exception) { "Unable to parse artifact definition '${info.id}'" }
                continue
            }

            // Load the artifact data snapshot.
            val dataFile = artifactDataDirectory / "data.json"
            val data = try {
                if (dataFile.exists()) {
                    gson.fromJson(dataFile.bufferedReader(), source.dataSnapshotTypeToken)
                } else {
                    @Suppress("UNCHECKED_CAST")
                    val snapshot = (source as ArtifactSource<ArtifactConfig, ArtifactData, ArtifactFilter, ArtifactFileMeta<ArtifactVersion>, ArtifactVersion>).fetchArtifactDataSnapshot(definition.config, null, artifactDataDirectory).getOrElse { exception ->
                        logger.error(exception) { "Unable to load artifact '${definition.id}'" }
                        continue
                    }
                    dataFile.writeText(gson.toJson(snapshot))
                    snapshot
                }
            } catch (exception: RuntimeException) {
                logger.error(exception) { "Unable to parse artifact data '${info.id}'" }
                continue
            }

            // Create the artifact.
            @Suppress("UNCHECKED_CAST")
            val artifact = createArtifact(
                definition.id,
                source as ArtifactSource<ArtifactConfig, ArtifactData, ArtifactFilter, ArtifactFileMeta<ArtifactVersion>, ArtifactVersion>,
                definition.config,
                data as ArtifactDataSnapshot<ArtifactData>,
                artifactDataDirectory,
                artifactRepositoryDirectory,
            )

            // Load artifact repository.
            artifact.loadRepository().getOrElse {
                logger.error(it) { "Failed loading the repository of artifact '${info.id}'" }
                continue
            }

            // Load artifact tags.
            artifact.loadTags().getOrElse {
                logger.error(it) { "Failed loading the tags of artifact '${info.id}'" }
                continue
            }

            // Register artifact.
            _artifacts[info.id] = artifact
        }
    }

    override fun <C : ArtifactConfig, D : ArtifactData, F : ArtifactFilter, M : ArtifactFileMeta<V>, S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> artifactsWithSource(
        sourceClass: KClass<S>,
    ): Map<String, ArtifactImpl<C, D, F, M, S, V>> {
        @Suppress("UNCHECKED_CAST")
        return artifacts
            .filter { it.value.source::class.isSubclassOf(sourceClass) }
            .mapValues { (_, value) -> value as ArtifactImpl<C, D, F, M, S, V> }
    }

    override fun <A : Artifact<*, *, *, *, *, *>> artifactsWithType(type: KType): Map<String, A> {
        @Suppress("UNCHECKED_CAST")
        return artifacts
            .filter { it.value.source.artifactType == type }
            .mapValues { (_, value) -> value as A }
    }

    override fun createArtifactLinkAt(descriptor: ArtifactDescriptor, destination: Path): Result<ArtifactInstallation> = runCatching {
        val artifact = artifacts[descriptor.artifact]
            ?: throw IllegalArgumentException("Unknown artifact '${descriptor.artifact}'")

        val tag = artifact.tags[descriptor.tag]
            ?: throw IllegalArgumentException("Unknown tag '${descriptor.tag}' for artifact ${descriptor.artifact}.")

        val fileData = artifact.versions[tag.version]
            ?: throw IllegalArgumentException("The version ${tag.version} of tag '${descriptor.tag}' of artifact ${descriptor.artifact} is not installed.")

        val sourceFile = artifact.repositoryDirectory / fileData.path

        val destinationFile = if (destination.isDirectory()) {
            destination / sourceFile.name
        } else {
            destination
        }

        // Copy the file.
        destinationFile.createParentDirectories()
        destinationFile.deleteIfExists()
        destinationFile.createLinkPointingTo(sourceFile)
        // sourceFile.copyTo(destinationFile, overwrite = true) // If a real copy should be created.

        ArtifactInstallation(
            artifact.id,
            descriptor.tag,
            tag.version,
            destinationFile,
        )
    }

    private fun registerArtifactSource(source: ArtifactSource<*, *, *, *, *>) {
        check(source.id !in this._sources) { "An artifact source with the id '${source.id}' is already registered'" }
        this._sources[source.id] = source
    }

    private fun artifactDataDirectory(artifactId: String): Path {
        return dataDirectory / artifactId
    }

    private fun artifactRepositoryDirectory(artifactId: String): Path {
        return dataDirectory / artifactId / "repository"
    }

    @JvmRecord
    private data class ArtifactInfo(
        val id: String,
        val source: String,
    )

    private fun <C : ArtifactConfig, D : ArtifactData, F : ArtifactFilter, M : ArtifactFileMeta<V>, S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> createArtifact(
        id: String,
        source: S,
        config: C,
        data: ArtifactDataSnapshot<D>,
        dataDirectory: Path,
        repositoryDirectory: Path,
    ): ArtifactImpl<C, D, F, M, S, V> {
        return ArtifactImpl(id, source, config, data, dataDirectory, repositoryDirectory)
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
