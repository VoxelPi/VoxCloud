package net.voxelpi.voxcloud.controller.command.command.artifact

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.artifact.source.fill.FillArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.fill.FillArtifactVersion
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.IntegerParser
import org.incendo.cloud.parser.standard.StringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import kotlin.io.path.name
import kotlin.time.measureTimedValue

class FillArtifactCommand {

    @OptIn(DelicateCoroutinesApi::class)
    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        // Install command for fill artifacts.
        commandManager.buildAndRegister("artifact") {
            literal("install")
            literal("fill")
            required("artifact", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { _, _ ->
                    controller.artifactService.artifactsWithSource(FillArtifactSource::class).keys
                }
            }

            required("version", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(FillArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()
                    artifact.data.data.versions.keys
                }
            }
            optional("build", IntegerParser.integerParser(0)) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(FillArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val versionId: String = context["version"]
                    val version = artifact.data.data.versions[versionId]
                        ?: return@blockingStrings emptyList()

                    version.builds.map { it.toString() }
                }
            }
            optional("download", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactId: String = context["artifact"]
                    val artifact = controller.artifactService.artifactsWithSource(FillArtifactSource::class)[artifactId]
                        ?: return@blockingStrings emptyList()

                    val versionId: String = context["version"]
                    val version = artifact.data.data.versions[versionId]
                        ?: return@blockingStrings emptyList()

                    val buildId: Int = context.getOrDefault("build", version.builds.max())
                    val build = artifact.data.data.builds[versionId]!![buildId]
                        ?: return@blockingStrings emptyList()

                    build.downloads.keys
                }
            }

            handler { context ->
                val artifactId: String = context["artifact"]
                val artifact = controller.artifactService.artifactsWithSource(FillArtifactSource::class)[artifactId] ?: run {
                    context.sender().sendMessage("No artifact with the id '$artifactId' exists")
                    return@handler
                }

                val versionId: String = context["version"]
                val version = artifact.data.data.versions[versionId] ?: run {
                    context.sender().sendMessage("Unknown version '$versionId' for artifact $artifactId")
                    return@handler
                }

                val buildId: Int = context.getOrDefault("build", version.builds.max())
                val build = artifact.data.data.builds[versionId]!![buildId] ?: run {
                    context.sender().sendMessage("Unknown build $buildId for version '$versionId' of artifact $artifactId")
                    return@handler
                }

                val download = context.getOrDefault("download", artifact.config.defaultDownload)
                if (download !in build.downloads) {
                    context.sender().sendMessage("Unknown download '$download' for build $buildId for version '$versionId' of artifact $artifactId")
                    return@handler
                }

                val artifactVersion = FillArtifactVersion(versionId, buildId, download)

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
