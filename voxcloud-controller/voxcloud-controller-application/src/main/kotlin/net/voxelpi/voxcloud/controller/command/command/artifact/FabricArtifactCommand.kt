package net.voxelpi.voxcloud.controller.command.command.artifact

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.artifact.source.fabric.FabricArtifact
import net.voxelpi.voxcloud.controller.artifact.source.fabric.FabricArtifactFilter
import net.voxelpi.voxcloud.controller.artifact.source.fabric.FabricArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.fabric.FabricArtifactTag
import net.voxelpi.voxcloud.controller.artifact.source.fabric.FabricArtifactVersion
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.BooleanParser.booleanParser
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import kotlin.io.path.name
import kotlin.time.measureTimedValue

class FabricArtifactCommand {

    @OptIn(DelicateCoroutinesApi::class)
    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val application = event.application
        val commandManager = event.commandManager

        // Install command for fabric artifacts.
        commandManager.buildAndRegister("artifact") {
            literal("install")
            literal("fabric")
            required("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(FabricArtifactSource::class).keys
                }
            }

            required("game_version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: FabricArtifact = artifactService.artifactsWithSource(FabricArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()
                    artifact.data.data.gameVersions
                }
            }
            optional("loader_version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: FabricArtifact = artifactService.artifactsWithSource(FabricArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()
                    artifact.data.data.loaderVersions
                }
            }
            optional("installer_version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: FabricArtifact = artifactService.artifactsWithSource(FabricArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()
                    artifact.data.data.installerVersions
                }
            }

            handler { context ->
                val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                val artifactId: String = context["artifact"]
                val artifact: FabricArtifact = artifactService.artifactsWithSource(FabricArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val gameVersion: String = context["game_version"]
                val loaderVersion: String = context.getOrDefault("loader_version", artifact.data.data.recommendedLoaderVersion)
                val installerVersion: String = context.getOrDefault("installer_version", artifact.data.data.recommendedInstallerVersion)
                val artifactVersion = FabricArtifactVersion(gameVersion, loaderVersion, installerVersion)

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

        // Create tag.
        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("create")
            literal("fabric")

            required("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(FabricArtifactSource::class).keys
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
            required("game_version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact = artifactService.artifactsWithSource(FabricArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    artifact.data.data.gameVersions
                }
            }
            optional("use_stable_loader", booleanParser())
            optional("use_stable_installer", booleanParser())

            handler { context ->
                val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                val artifactId: String = context["artifact"]
                val artifact: FabricArtifact = artifactService.artifactsWithSource(FabricArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val tagId: String = context["tag"]

                val userStableLoader: Boolean = context.getOrDefault("use_stable_loader", true)
                val userStableInstaller: Boolean = context.getOrDefault("use_stable_installer", true)

                val gameVersion: String = context["game_version"]
                val filter = FabricArtifactFilter(gameVersion, userStableLoader, userStableInstaller)

                application.coroutineScope.launch(Dispatchers.IO) {
                    commandCreateTag(context, artifact, tagId, filter)
                }
            }
        }

        // Create tag.
        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("install")
            literal("fabric")

            required("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(FabricArtifactSource::class).keys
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
            required("loader_version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: FabricArtifact = artifactService.artifactsWithSource(FabricArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val tagId: String = context["tag"]
                    val tag: FabricArtifactTag = artifact.tags[tagId]
                        ?: return@blockingStrings emptyList()

                    if (tag.filter.useRecommendedLoader) {
                        listOf(artifact.data.data.recommendedLoaderVersion)
                    } else {
                        artifact.data.data.loaderVersions
                    }
                }
            }
            optional("installer_version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: FabricArtifact = artifactService.artifactsWithSource(FabricArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val tagId: String = context["tag"]
                    val tag: FabricArtifactTag = artifact.tags[tagId]
                        ?: return@blockingStrings emptyList()

                    if (tag.filter.useRecommendedInstaller) {
                        listOf(artifact.data.data.recommendedInstallerVersion)
                    } else {
                        artifact.data.data.installerVersions
                    }
                }
            }

            handler { context ->
                val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                val artifactId: String = context["artifact"]
                val artifact: FabricArtifact = artifactService.artifactsWithSource(FabricArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val tagId: String = context["tag"]
                val tag: FabricArtifactTag = artifact.tags[tagId] ?: run {
                    context.sender().sendMessage("Unknown tag '$tagId' for artifact $artifactId")
                    return@handler
                }

                val loaderVersion: String = context.get("loader_version")
                val installerVersion: String = context.getOrDefault("installer_version", tag.version.installerVersion)

                // Create the new version
                val newVersion = FabricArtifactVersion(tag.filter.gameVersion, loaderVersion, installerVersion)
                application.coroutineScope.launch(Dispatchers.IO) {
                    commandCreateTagWithVersion(context, artifact, tagId, tag.filter, newVersion)
                }
            }
        }
    }
}
