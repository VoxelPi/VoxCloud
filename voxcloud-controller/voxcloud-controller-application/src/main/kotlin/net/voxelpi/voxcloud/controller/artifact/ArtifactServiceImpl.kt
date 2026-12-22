package net.voxelpi.voxcloud.controller.artifact

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.serialization.gson.InstancePlatformSerializer
import net.voxelpi.voxcloud.cloud.api.serialization.gson.InstantSerializer
import net.voxelpi.voxcloud.cloud.api.serialization.gson.PathSerializer
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDeployment
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDescriptor
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactService
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import net.voxelpi.voxcloud.controller.api.artifact.InstallationStep
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.api.serialization.gson.InstallationStepSerializer
import net.voxelpi.voxcloud.controller.artifact.source.fabric.FabricArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.fill.FillArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.modrinth.ModrinthArtifactSource
import java.nio.file.Path
import java.time.Instant
import kotlin.io.path.absolute
import kotlin.io.path.bufferedReader
import kotlin.io.path.div
import kotlin.io.path.listDirectoryEntries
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
        registerTypeHierarchyAdapter(InstallationStep::class.java, InstallationStepSerializer)
        setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        setPrettyPrinting()
    }.create()

    override val sources: Map<String, ArtifactSource<*, *, *, *, *>>
        field = mutableMapOf<String, ArtifactSource<*, *, *, *, *>>()

    override val artifacts: Map<String, ArtifactImpl<*, *, *, *, *>>
        field = mutableMapOf<String, ArtifactImpl<*, *, *, *, *>>()

    init {
        // Register artifact sources.
        registerArtifactSource(FabricArtifactSource)
        registerArtifactSource(FillArtifactSource)
        registerArtifactSource(LocalArtifactSource)
        registerArtifactSource(ModrinthArtifactSource)
    }

    suspend fun load() {
        for (file in configDirectory.listDirectoryEntries("*.json")) {
            // Get the id & source id of the artifact.
            (val id, val sourceId = source) = try {
                gson.fromJson(file.bufferedReader(), ArtifactInfo::class.java)
            } catch (exception: RuntimeException) {
                logger.error(exception) { "Unable to parse artifact definition '${file.absolute().normalize()}'" }
                continue
            }

            // Get the source for the artifact.
            val source = sources[sourceId] ?: run {
                logger.error { "Failed to load artifact '$id': Unknown artifact source '$sourceId'" }
                continue
            }

            // Load the artifact.
            val artifact = parseAndLoadArtifact(id, source, file).getOrElse {
                logger.error(it) { "Failed to load artifact '$id'" }
                continue
            }

            // Register the artifact.
            artifacts[id] = artifact
        }

        logger.info { "Loaded artifacts (${artifacts.size})" }
    }

    private suspend fun <C : ArtifactConfig, D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> parseAndLoadArtifact(
        id: String,
        source: S,
        definitionFile: Path,
    ): Result<ArtifactImpl<D, F, M, ArtifactConfiguredSource<C, D, F, M, S, V>, V>> = runCatching {
        // Parse the artifact definition file.
        val definition = runCatching {
            gson.fromJson(definitionFile.bufferedReader(), source.definitionTypeToken)!!
        }.getOrElse {
            throw IllegalStateException("Failed to parse artifact definition", it)
        }

        // Load the artifact.
        return@runCatching ArtifactImpl.create(id, source, definition, dataDirectory / id, definition.deployment, gson).getOrThrow()
    }

    override fun <C : ArtifactConfig, D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> artifactsWithSource(
        sourceClass: KClass<S>,
    ): Map<String, ArtifactImpl<D, F, M, ArtifactConfiguredSource<C, D, F, M, S, V>, V>> {
        @Suppress("UNCHECKED_CAST")
        return artifacts
            .filter { it.value.source.source::class.isSubclassOf(sourceClass) }
            .mapValues { [_, value] -> value as ArtifactImpl<D, F, M, ArtifactConfiguredSource<C, D, F, M, S, V>, V> }
    }

    override fun <A : Artifact<*, *, *, *, *>> artifactsWithType(type: KType): Map<String, A> {
        @Suppress("UNCHECKED_CAST")
        return artifacts
            .filter { it.value.source.source.artifactType == type }
            .mapValues { [_, value] -> value as A }
    }

    override fun createArtifactLinkAt(descriptor: ArtifactDescriptor, destination: Path): Result<ArtifactDeployment> = runCatching {
        val artifact = artifacts[descriptor.artifact]
            ?: throw IllegalArgumentException("Unknown artifact '${descriptor.artifact}'")

        return artifact.deployArtifactAt(descriptor.tag, destination)
    }

    private fun registerArtifactSource(source: ArtifactSource<*, *, *, *, *>) {
        check(source.id !in sources) { "An artifact source with the id '${source.id}' is already registered'" }
        sources[source.id] = source
    }

    @JvmRecord
    private data class ArtifactInfo(
        val id: String,
        val source: String,
    )

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
