package net.voxelpi.voxcloud.controller.command.command.artifact

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.artifact.source.fill.FillArtifact
import net.voxelpi.voxcloud.controller.artifact.source.fill.FillArtifactData
import net.voxelpi.voxcloud.controller.artifact.source.fill.FillArtifactFilter
import net.voxelpi.voxcloud.controller.artifact.source.fill.FillArtifactTag
import net.voxelpi.voxcloud.controller.artifact.source.fill.FillArtifactVersion
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CloudCommandSender
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import net.voxelpi.voxcloud.controller.command.parser.typedArtifactParser
import net.voxelpi.voxcloud.controller.util.FIllDownloadsAPI
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.EnumParser.enumParser
import org.incendo.cloud.parser.standard.IntegerParser.integerParser
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import kotlin.io.path.name
import kotlin.time.measureTimedValue

class FillArtifactCommand {

    @OptIn(DelicateCoroutinesApi::class)
    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val application = event.application
        val commandManager = event.commandManager

        // Install command for fill artifacts.
        commandManager.buildAndRegister("artifact") {
            literal("install")
            literal("fill")
            required("artifact", typedArtifactParser<CloudCommandSender, FillArtifact>())

            required("version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: FillArtifact = context["artifact"]
                    artifact.data.data.versions.keys
                }
            }
            optional("build", integerParser(0)) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: FillArtifact = context["artifact"]

                    val versionId: String = context["version"]
                    val version = artifact.data.data.versions[versionId]
                        ?: return@blockingStrings emptyList()

                    version.builds.map { it.toString() }
                }
            }
            optional("download", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: FillArtifact = context["artifact"]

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
                val artifact: FillArtifact = context["artifact"]

                val versionId: String = context["version"]
                val version = artifact.data.data.versions[versionId] ?: run {
                    context.sender().sendMessage("Unknown version '$versionId' for artifact ${artifact.id}")
                    return@handler
                }

                val buildId: Int = context.getOrDefault("build", version.builds.max())
                val build = artifact.data.data.builds[versionId]!![buildId] ?: run {
                    context.sender().sendMessage("Unknown build $buildId for version '$versionId' of artifact ${artifact.id}")
                    return@handler
                }

                val download = context.getOrDefault("download", artifact.config.defaultDownload)
                if (download !in build.downloads) {
                    context.sender().sendMessage("Unknown download '$download' for build $buildId for version '$versionId' of artifact ${artifact.id}")
                    return@handler
                }

                val artifactVersion = FillArtifactVersion(versionId, buildId, download)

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
            literal("fill")

            required("artifact", typedArtifactParser<CloudCommandSender, FillArtifact>())
            required("tag", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: FillArtifact = context["artifact"]
                    artifact.tags.keys
                }
            }
            required("version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: FillArtifact = context["artifact"]
                    artifact.data.data.versions.keys
                }
            }
            optional("download", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: FillArtifact = context["artifact"]

                    val versionId: String = context["version"]
                    artifact.data.data.builds[versionId]?.values?.flatMap { it.downloads.keys }?.toSet() ?: emptySet()
                }
            }
            optional("channel", enumParser(FIllDownloadsAPI.Channel::class.java))

            handler { context ->
                val artifact: FillArtifact = context["artifact"]

                val tagId: String = context["tag"]

                val versionId: String = context["version"]
                if (versionId !in artifact.data.data.versions) {
                    context.sender().sendMessage("Unknown version '$versionId' for artifact ${artifact.id}")
                    return@handler
                }

                val download = context.getOrDefault("download", artifact.config.defaultDownload)
                val channel = context.getOrDefault("channel", FIllDownloadsAPI.Channel.STABLE)

                val filter = FillArtifactFilter(versionId, download, channel)

                application.coroutineScope.launch(Dispatchers.IO) {
                    commandCreateTag(context, artifact, tagId, filter)
                }
            }
        }

        // Create tag.
        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("install")
            literal("fill")

            required("artifact", typedArtifactParser<CloudCommandSender, FillArtifact>())
            required("tag", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifactId: String = context["artifact"]
                    val artifact = artifactService.artifacts[artifactId] ?: return@blockingStrings emptyList()
                    artifact.tags.keys
                }
            }
            required("build", integerParser(0)) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: FillArtifact = context["artifact"]

                    val tagId: String = context["tag"]
                    val tag: FillArtifactTag = artifact.tags[tagId]
                        ?: return@blockingStrings emptyList()

                    val version = artifact.data.data.versions[tag.filter.version]
                        ?: return@blockingStrings emptyList()

                    version.builds
                        .filter { isBuildValidForTag(it, tag, artifact.data.data) }
                        .map { it.toString() }
                }
            }

            handler { context ->
                val artifact: FillArtifact = context["artifact"]

                val tagId: String = context["tag"]
                val tag: FillArtifactTag = artifact.tags[tagId] ?: run {
                    context.sender().sendMessage("Unknown tag '$tagId' for artifact ${artifact.id}")
                    return@handler
                }

                val build: Int = context["build"]
                if (!isBuildValidForTag(build, tag, artifact.data.data)) {
                    context.sender().sendMessage("Build $build of version ${tag.version} of artifact ${artifact.id} does not meet the requirements of the tag $tagId")
                    return@handler
                }

                // Create the new version
                val newVersion = FillArtifactVersion(tag.filter.version, build, tag.filter.download)
                application.coroutineScope.launch(Dispatchers.IO) {
                    commandCreateTagWithVersion(context, artifact, tagId, tag.filter, newVersion)
                }
            }
        }
    }

    private fun isBuildValidForTag(build: Int, tag: ArtifactTag<FillArtifactFilter, FillArtifactVersion>, data: FillArtifactData): Boolean {
        val buildData = data.builds[tag.filter.version]?.get(build)
            ?: return false
        return buildData.channel.isAtLeast(tag.filter.channel) && tag.filter.download in buildData.downloads
    }
}
