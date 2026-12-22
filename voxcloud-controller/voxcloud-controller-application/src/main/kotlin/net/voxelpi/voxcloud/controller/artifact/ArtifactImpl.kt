package net.voxelpi.voxcloud.controller.artifact

import com.google.gson.Gson
import net.voxelpi.voxcloud.controller.ControllerApplication
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConsumer
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDeployment
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDeploymentOptions
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactUsage
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallation
import net.voxelpi.voxcloud.controller.api.artifact.repository.ArtifactInstallationMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.artifact.catalog.ArtifactCatalogImpl
import net.voxelpi.voxcloud.controller.artifact.repository.ArtifactRepositoryImpl
import net.voxelpi.voxcloud.controller.artifact.tags.ArtifactTagListImpl
import java.nio.file.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.createLinkPointingTo
import kotlin.io.path.createParentDirectories
import kotlin.io.path.deleteIfExists
import kotlin.io.path.div
import kotlin.io.path.isDirectory
import kotlin.io.path.name
import kotlin.text.replace

class ArtifactImpl<D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, out S : ArtifactConfiguredSource<*, D, F, M, *, V>, V : ArtifactVersion>(
    override val id: String,
    override val source: S,
    override val catalog: ArtifactCatalogImpl<D, F, M, S, V>,
    override val repository: ArtifactRepositoryImpl<D, F, M, S, V>,
    override val tags: ArtifactTagListImpl<D, F, M, S, V>,
    val dataDirectory: Path,
    val deploymentConfiguration: ArtifactDeploymentOptions,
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
        val installation = repository[tag.version]
            ?: throw IllegalArgumentException("The version ${tag.version} of artifact $id is not installed.")

        val sourceFile = repository.repositoryDirectory / installation.path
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
            ArtifactDeploymentOptions(
                jvmArguments = buildList {
                    addAll(
                        deploymentConfiguration.jvmArguments.map {
                            it
                                .replace("{artifact_id}", source.id)
                                .replace("{artifact_file}", sourceFile.absolutePathString())
                                .replace("{artifact_directory}", sourceFile.parent.absolutePathString())
                        }
                    )
                    addAll(catalog.jvmFlags(installation.meta.artifactFileVersion()))
                },
                environment = buildMap {
                    putAll(
                        deploymentConfiguration.environment.mapValues { (key, value) ->
                            value
                                .replace("{artifact_id}", source.id)
                                .replace("{artifact_file}", sourceFile.absolutePathString())
                                .replace("{artifact_directory}", sourceFile.parent.absolutePathString())
                        }
                    )
                }
            ),
        )
    }

    override fun collectUsage(): List<ArtifactUsage<V>> {
        val instanceTemplateService = ControllerApplication.controller.instanceTemplateService
        val instanceService = ControllerApplication.controller.instanceService

        return buildList {
            // Collect all versions that are used by a tag.
            for ([tagId, tag] in tags.tags) {
                add(ArtifactUsage(tag.version, ArtifactConsumer.Tag(tagId)))
            }

            // Collect all versions that are used by the proxy template.
            instanceTemplateService.proxyTemplate()?.let { (val application, val addons) ->
                val consumer = ArtifactConsumer.ProxyTemplate
                if (application.artifact == id) {
                    tags[application.tag]?.version?.let { add(ArtifactUsage(it, consumer)) }
                }
                for ((val artifact, val tag) in addons) {
                    if (artifact == id) {
                        tags[tag]?.version?.let { add(ArtifactUsage(it, consumer)) }
                    }
                }
            }

            // Collect all versions that are used by a server template.
            for ((val templateId = id, val application, val addons) in instanceTemplateService.serverTemplates()) {
                val consumer = ArtifactConsumer.ServerTemplate(templateId)
                if (application.artifact == id) {
                    tags[application.tag]?.version?.let { add(ArtifactUsage(it, consumer)) }
                }
                for ((val artifact, val tag) in addons) {
                    if (artifact == id) {
                        tags[tag]?.version?.let { add(ArtifactUsage(it, consumer)) }
                    }
                }
            }

            // Collect all versions that are used by a proxy instance.
            instanceService.proxy()?.let { proxy ->
                val consumer = ArtifactConsumer.ProxyInstance(proxy.id)
                proxy.installedApplication?.let { (val artifact, val version) ->
                    if (artifact == id) {
                        @Suppress("UNCHECKED_CAST")
                        add(ArtifactUsage(version as V, consumer))
                    }
                }
                for ((val artifact, val version) in proxy.installedAddons) {
                    if (artifact == id) {
                        @Suppress("UNCHECKED_CAST")
                        add(ArtifactUsage(version as V, consumer))
                    }
                }
            }

            // Collect all versions that are used by a server instance.
            for (server in instanceService.servers().values) {
                val consumer = ArtifactConsumer.ServerInstance(server.id)
                server.installedApplication?.let { (val artifact, val version) ->
                    if (artifact == id) {
                        @Suppress("UNCHECKED_CAST")
                        add(ArtifactUsage(version as V, consumer))
                    }
                }
                for ((val artifact, val version) in server.installedAddons) {
                    if (artifact == id) {
                        @Suppress("UNCHECKED_CAST")
                        add(ArtifactUsage(version as V, consumer))
                    }
                }
            }
        }
    }

    override suspend fun purge(): Result<List<ArtifactInstallation<M>>> = runCatching {
        val unusedVersions = repository.versions - collectUsage().map { it.version }.toSet()
        return@runCatching buildList {
            for (version in unusedVersions) {
                repository.uninstall(version).getOrThrow()?.let { add(it) }
            }
        }
    }

    companion {

        suspend fun <C : ArtifactConfig, D : ArtifactCatalogState, F : ArtifactFilter, M : ArtifactInstallationMeta<V>, S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> create(
            id: String,
            source: S,
            definition: ArtifactDefinition<C>,
            dataDirectory: Path,
            deploymentConfiguration: ArtifactDeploymentOptions,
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
                definition.installationSteps,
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
            return@runCatching ArtifactImpl(id, configuredSource, catalog, repository, tags, dataDirectory, deploymentConfiguration)
        }
    }
}
