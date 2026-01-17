package net.voxelpi.voxcloud.controller.command.command.artifact

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.artifact.source.modrinth.ModrinthArtifact
import net.voxelpi.voxcloud.controller.artifact.source.modrinth.ModrinthArtifactFilter
import net.voxelpi.voxcloud.controller.artifact.source.modrinth.ModrinthArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.modrinth.ModrinthArtifactTag
import net.voxelpi.voxcloud.controller.artifact.source.modrinth.ModrinthArtifactVersion
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import net.voxelpi.voxcloud.controller.util.ModrinthAPI
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.EnumParser.enumParser
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import kotlin.io.path.name
import kotlin.time.measureTimedValue

class ModrinthArtifactCommand {

    @OptIn(DelicateCoroutinesApi::class)
    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val application = event.application
        val commandManager = event.commandManager

        // Install command for modrinth artifacts.
        commandManager.buildAndRegister("artifact") {
            literal("install")
            literal("modrinth")
            required("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(ModrinthArtifactSource::class).keys
                }
            }

            literal("slug")

            required("version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()
                    artifact.data.data.versions.keys
                }
            }

            handler { context ->
                val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                val artifactId: String = context["artifact"]
                val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val versionId: String = context["version"]
                val version = artifact.data.data.versions[versionId] ?: run {
                    context.sender().sendMessage("Unknown version '$versionId' for artifact $artifactId")
                    return@handler
                }

                val artifactVersion = ModrinthArtifactVersion(version.versionNumber, version.id)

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

        // Install command for modrinth artifacts.
        commandManager.buildAndRegister("artifact") {
            literal("install")
            literal("modrinth")
            required("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(ModrinthArtifactSource::class).keys
                }
            }

            required("loader", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    artifact.data.data.versions.values.flatMap { it.loaders }.toSet()
                }
            }
            required("game_version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val loader: String = context["loader"]

                    artifact.data.data.versions.values.filter { loader in it.loaders }.flatMap { it.gameVersions }
                }
            }
            optional("version_number", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val loader: String = context["loader"]
                    val gameVersion: String = context["game_version"]

                    artifact.data.data.versions.values.filter { gameVersion in it.gameVersions && loader in it.loaders }.map { it.versionNumber }
                }
            }

            handler { context ->
                val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                val artifactId: String = context["artifact"]
                val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val loader: String = context["loader"]
                val gameVersion: String = context["game_version"]

                if (artifact.data.data.versions.values.none { gameVersion in it.gameVersions && loader in it.loaders }) {
                    context.sender().sendMessage("No version exist of artifact $artifactId for $loader $gameVersion")
                    return@handler
                }

                val versionNumber: String = context.getOrDefault(
                    "version_number",
                    artifact.data.data.versions.values
                        .filter { gameVersion in it.gameVersions && loader in it.loaders }
                        .maxBy { it.datePublished }.versionNumber
                )

                val version = artifact.data.data.versions.values.firstOrNull { it.versionNumber == versionNumber && gameVersion in it.gameVersions && loader in it.loaders } ?: run {
                    context.sender().sendMessage("No version $versionNumber exist for $loader $gameVersion for artifact $artifactId")
                    return@handler
                }

                val artifactVersion = ModrinthArtifactVersion(version.versionNumber, version.id)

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
            literal("modrinth")

            required("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(ModrinthArtifactSource::class).keys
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
            required("loader", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    artifact.data.data.versions.values.flatMap { it.loaders }.toSet()
                }
            }
            required("game_version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val loader: String = context["loader"]

                    artifact.data.data.versions.values.filter { loader in it.loaders }.flatMap { it.gameVersions }
                }
            }
            optional("channel", enumParser(ModrinthAPI.VersionType::class.java))

            handler { context ->
                val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                val artifactId: String = context["artifact"]
                val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val tagId: String = context["tag"]

                val loader: String = context["loader"]
                val gameVersion: String = context["game_version"]
                val channel = context.getOrDefault("channel", ModrinthAPI.VersionType.RELEASE)

                val filter = ModrinthArtifactFilter(loader, gameVersion, channel)

                application.coroutineScope.launch(Dispatchers.IO) {
                    commandCreateTag(context, artifact, tagId, filter)
                }
            }
        }

        // Create tag.
        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("install")
            literal("modrinth")

            required("artifact", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    artifactService.artifactsWithSource(ModrinthArtifactSource::class).keys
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
            required("version_number", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val tagId: String = context["tag"]
                    val tag: ModrinthArtifactTag = artifact.tags[tagId]
                        ?: return@blockingStrings emptyList()

                    artifact.data.data.versions.values
                        .filter { tag.filter.gameVersion in it.gameVersions && tag.filter.loader in it.loaders && it.versionType.isAtLeast(tag.filter.versionType) }
                        .map { it.versionNumber }
                }
            }

            handler { context ->
                val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                val artifactId: String = context["artifact"]
                val artifact: ModrinthArtifact = artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val tagId: String = context["tag"]
                val tag: ModrinthArtifactTag = artifact.tags[tagId] ?: run {
                    context.sender().sendMessage("Unknown tag '$tagId' for artifact $artifactId")
                    return@handler
                }

                val versionNumber: String = context.get("version_number")
                val version = artifact.data.data.versions.values.firstOrNull { it.versionNumber == versionNumber && tag.filter.gameVersion in it.gameVersions && tag.filter.loader in it.loaders && it.versionType.isAtLeast(tag.filter.versionType) } ?: run {
                    context.sender().sendMessage("No version $versionNumber exist for ${tag.filter.loader} ${tag.filter.gameVersion} for artifact $artifactId that meets the requirements of tag $tagId")
                    return@handler
                }

                // Create the new version
                val newVersion = ModrinthArtifactVersion(version.versionNumber, version.id)
                application.coroutineScope.launch(Dispatchers.IO) {
                    commandCreateTagWithVersion(context, artifact, tagId, tag.filter, newVersion)
                }
            }
        }
    }
}
