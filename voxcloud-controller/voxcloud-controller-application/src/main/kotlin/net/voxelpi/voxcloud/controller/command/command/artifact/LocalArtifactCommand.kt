package net.voxelpi.voxcloud.controller.command.command.artifact

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileData
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifact
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifactFileMeta
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifactFilter
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifactTag
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifactVersion
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.getOrNull
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import kotlin.io.path.name
import kotlin.time.measureTime
import kotlin.time.measureTimedValue

class LocalArtifactCommand {

    @OptIn(DelicateCoroutinesApi::class)
    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val application = event.application
        val commandManager = event.commandManager

        // Install command for local artifacts.
        commandManager.buildAndRegister("artifact") {
            literal("install")
            literal("local")
            required("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(LocalArtifactSource::class).keys
                }
            }

            required("variant", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: LocalArtifact = artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    artifact.data.data.variants.keys
                }
            }
            required("version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: LocalArtifact = artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val variantId: String = context["variant"]
                    val variant = artifact.data.data.variants[variantId]
                        ?: return@blockingStrings emptyList()

                    variant.versions.keys
                }
            }

            handler { context ->
                val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                val artifactId: String = context["artifact"]
                val artifact: LocalArtifact = artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val variantId: String = context["variant"]
                val variant = artifact.data.data.variants[variantId] ?: run {
                    context.sender().sendMessage("Unknown variant '$variantId' for artifact $artifactId")
                    return@handler
                }

                val versionId: String = context["version"]
                if (versionId !in variant.versions) {
                    context.sender().sendMessage("Unknown version '$versionId' for variant '$variantId' of artifact $artifactId")
                    return@handler
                }

                val artifactVersion = LocalArtifactVersion(variantId, versionId)

                application.coroutineScope.launch(Dispatchers.IO) {
                    val (value, duration) = measureTimedValue {
                        artifact.install(artifactVersion).getOrElse {
                            context.sender().sendMessage("Failed to install artifact: ${it.message}")
                            return@launch
                        }
                    }
                    context.sender().sendMessage("Installed artifact ${value.path.name} in $duration")
                }
            }
        }

        // Install command for local artifacts.
        commandManager.buildAndRegister("artifact") {
            literal("installall")
            literal("local")

            optional("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(LocalArtifactSource::class).keys
                }
            }
            optional("variant", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"] // Only parsed if an artifact is specified.
                    val artifact: LocalArtifact = artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    artifact.data.data.variants.keys
                }
            }

            handler { context ->
                val filterArtifactId: String? = context.getOrNull("artifact")
                val filterVariantId: String? = context.getOrNull("variant")

                application.coroutineScope.launch(Dispatchers.IO) {
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val installedArtifactIds = mutableSetOf<String>()
                    val installedArtifactFiles = mutableListOf<ArtifactFileData<LocalArtifactFileMeta>>()
                    val duration = measureTime {
                        for ((artifactId, artifact: LocalArtifact) in artifactService.artifactsWithSource(LocalArtifactSource::class)) {
                            // Only update specific artifact if specified.
                            if (filterArtifactId != null && filterArtifactId != artifactId) {
                                continue
                            }
                            installedArtifactIds.add(artifactId)

                            for ((variantId, variant) in artifact.data.data.variants) {
                                // Only update specific variant if specified.
                                if (filterVariantId != null && filterVariantId != variantId) {
                                    continue
                                }

                                for ((versionId, version) in variant.versions) {
                                    val artifactVersion = LocalArtifactVersion(variantId, versionId)

                                    // Skip if file is unchanged.
                                    val availableHash = version.sha256
                                    val existingHash = artifact.versions[artifactVersion]?.sha256
                                    if (existingHash != null && availableHash == existingHash) {
                                        continue
                                    }

                                    val value = artifact.install(artifactVersion).getOrElse {
                                        context.sender().sendMessage("Failed to install artifact: ${it.message}")
                                        continue
                                    }
                                    installedArtifactFiles.add(value)
                                }
                            }
                        }
                    }
                    context.sender().sendMessage("Installed a total of ${installedArtifactFiles.size} files for ${installedArtifactIds.size} artifacts in $duration")
                }
            }
        }

        // Create tag.
        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("create")
            literal("local")

            required("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(LocalArtifactSource::class).keys
                }
            }
            required("tag", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact = artifactService.artifacts[artifactId] ?: return@blockingStrings emptyList()
                    artifact.tags.keys
                }
            }
            required("variant", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: LocalArtifact = artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    artifact.data.data.variants.keys
                }
            }

            handler { context ->
                val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                val artifactId: String = context["artifact"]
                val artifact: LocalArtifact = artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val tagId: String = context["tag"]

                val variantId: String = context["variant"]
                if (variantId !in artifact.data.data.variants) {
                    context.sender().sendMessage("Unknown variant '$variantId' for artifact $artifactId")
                    return@handler
                }

                val filter = LocalArtifactFilter(variantId)

                application.coroutineScope.launch(Dispatchers.IO) {
                    commandCreateTag(context, artifact, tagId, filter)
                }
            }
        }

        // Create tag.
        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("install")
            literal("local")

            required("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(LocalArtifactSource::class).keys
                }
            }
            required("tag", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact = artifactService.artifacts[artifactId] ?: return@blockingStrings emptyList()
                    artifact.tags.keys
                }
            }
            required("version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: LocalArtifact = artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val tagId: String = context["tag"]
                    val tag: LocalArtifactTag = artifact.tags[tagId]
                        ?: return@blockingStrings emptyList()

                    val variant = artifact.data.data.variants[tag.filter.variant]
                        ?: return@blockingStrings emptyList()

                    variant.versions.keys
                }
            }

            handler { context ->
                val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                val artifactId: String = context["artifact"]
                val artifact: LocalArtifact = artifactService.artifactsWithSource(LocalArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val tagId: String = context["tag"]
                val tag: LocalArtifactTag = artifact.tags[tagId] ?: run {
                    context.sender().sendMessage("Unknown tag '$tagId' for artifact $artifactId")
                    return@handler
                }

                val variant = artifact.data.data.variants[tag.filter.variant] ?: run {
                    context.sender().sendMessage("Unknown variant '${tag.filter.variant}' for artifact $artifactId")
                    return@handler
                }

                val versionId: String = context["version"]
                if (versionId !in variant.versions) {
                    context.sender().sendMessage("Unknown version '$versionId' for variant '$tag.filter.variant' of artifact $artifactId")
                    return@handler
                }

                // Create the new version
                val newVersion = LocalArtifactVersion(tag.filter.variant, versionId)
                application.coroutineScope.launch(Dispatchers.IO) {
                    commandCreateTagWithVersion(context, artifact, tagId, tag.filter, newVersion)
                }
            }
        }
    }
}
