package net.voxelpi.voxcloud.controller.command.command.artifact

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.artifact.source.modrinth.ModrinthArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.modrinth.ModrinthArtifactVersion
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import net.voxelpi.voxcloud.controller.util.ModrinthAPI
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.StringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import kotlin.io.path.name
import kotlin.time.measureTimedValue

class ModrinthArtifactCommand {

    @OptIn(DelicateCoroutinesApi::class)
    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        // Install command for modrinth artifacts.
        commandManager.buildAndRegister("artifact") {
            literal("install")
            literal("modrinth")
            required("artifact", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { _, _ ->
                    controller.artifactService.artifactsWithSource(ModrinthArtifactSource::class).keys
                }
            }

            literal("slug")

            required("version", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()
                    artifact.data.data.versions.keys
                }
            }
            optional("download", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val versionId: String = context["version"]
                    val version = artifact.data.data.versions[versionId]
                        ?: return@blockingStrings emptyList()

                    version.files.map(ModrinthAPI.VersionInfo.File::filename)
                }
            }

            handler { context ->
                val artifactId: String = context["artifact"]
                val artifact = controller.artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val versionId: String = context["version"]
                val version = artifact.data.data.versions[versionId] ?: run {
                    context.sender().sendMessage("Unknown version '$versionId' for artifact $artifactId")
                    return@handler
                }

                val downloadId = context.getOrDefault("download", version.files.first(ModrinthAPI.VersionInfo.File::primary).filename)
                if (downloadId !in version.files.map(ModrinthAPI.VersionInfo.File::filename)) {
                    context.sender().sendMessage("Unknown download '$downloadId' for version $versionId of artifact $artifactId")
                    return@handler
                }

                val artifactVersion = ModrinthArtifactVersion(versionId, downloadId)

                controller.coroutineScope.launch(Dispatchers.IO) {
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
            required("artifact", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { _, _ ->
                    controller.artifactService.artifactsWithSource(ModrinthArtifactSource::class).keys
                }
            }

            required("platform", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    artifact.data.data.versions.values.flatMap { it.loaders }.toSet()
                }
            }
            required("game_version", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val platform: String = context["platform"]

                    artifact.data.data.versions.values.filter { platform in it.loaders }.flatMap { it.gameVersions }
                }
            }
            optional("version_number", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val platform: String = context["platform"]
                    val gameVersion: String = context["game_version"]

                    artifact.data.data.versions.values.filter { gameVersion in it.gameVersions && platform in it.loaders }.map { it.versionNumber }
                }
            }
            optional("download", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val platform: String = context["platform"]
                    val gameVersion: String = context["game_version"]
                    val versionNumber: String = context["version_number"] // A download can only be specified if a version has been specified

                    val version = artifact.data.data.versions.values.firstOrNull { it.versionNumber == versionNumber && gameVersion in it.gameVersions && platform in it.loaders }
                        ?: return@blockingStrings emptyList()

                    version.files.map(ModrinthAPI.VersionInfo.File::filename)
                }
            }

            handler { context ->
                val artifactId: String = context["artifact"]
                val artifact = controller.artifactService.artifactsWithSource(ModrinthArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val platform: String = context["platform"]
                val gameVersion: String = context["game_version"]

                if (artifact.data.data.versions.values.none { gameVersion in it.gameVersions && platform in it.loaders }) {
                    context.sender().sendMessage("No version exist of artifact $artifactId for $platform $gameVersion")
                    return@handler
                }

                val versionNumber: String = context.getOrDefault(
                    "version_number",
                    artifact.data.data.versions.values
                        .filter { gameVersion in it.gameVersions && platform in it.loaders }
                        .maxBy { it.datePublished }.versionNumber
                )

                val version = artifact.data.data.versions.values.firstOrNull { it.versionNumber == versionNumber && gameVersion in it.gameVersions && platform in it.loaders } ?: run {
                    context.sender().sendMessage("No version $versionNumber exist for $platform $gameVersion for artifact $artifactId")
                    return@handler
                }

                val downloadId = context.getOrDefault("download", version.files.first(ModrinthAPI.VersionInfo.File::primary).filename)
                if (downloadId !in version.files.map(ModrinthAPI.VersionInfo.File::filename)) {
                    context.sender().sendMessage("Unknown download '$downloadId' for version $versionNumber of artifact $artifactId")
                    return@handler
                }

                val artifactVersion = ModrinthArtifactVersion(version.id, downloadId)

                controller.coroutineScope.launch(Dispatchers.IO) {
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
    }
}
