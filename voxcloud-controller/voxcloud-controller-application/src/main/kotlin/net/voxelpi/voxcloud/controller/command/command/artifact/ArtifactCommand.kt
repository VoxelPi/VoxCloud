package net.voxelpi.voxcloud.controller.command.command.artifact

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion
import net.voxelpi.voxcloud.controller.artifact.ArtifactImpl
import net.voxelpi.voxcloud.controller.command.CloudCommandManager
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import net.voxelpi.voxcloud.controller.command.parser.artifactParser
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.StringParser
import org.incendo.cloud.suggestion.SuggestionProvider
import java.time.Duration
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlin.time.TimedValue
import kotlin.time.measureTime
import kotlin.time.measureTimedValue

class ArtifactCommand {

    @OptIn(DelicateCoroutinesApi::class)
    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.application
        val commandManager = event.commandManager

        commandManager.buildAndRegister("artifact") {
            literal("fetch")

            handler { context ->
                controller.coroutineScope.launch(Dispatchers.IO) {
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]

                    // Launch all requests in parallel.
                    val (results, totalDuration) = measureTimedValue {
                        artifactService.artifacts.values.map { artifact ->
                            async {
                                artifact.id to measureTimedValue {
                                    artifact.fetch()
                                }
                            }
                        }.awaitAll().toMap()
                    }

                    // Check if all requests could be completed successfully.
                    results.entries.find { it.value.value.isFailure }?.let { (artifactId, value) ->
                        val (result, duration) = value
                        result.onFailure {
                            context.sender().sendMessage("Failed to fetch artifact ${artifactId}: ${it::class.simpleName} ${it.message}")
                        }
                    }
                    val fetchedArtifacts = results.mapValues { (_, value) ->
                        TimedValue(value.value.getOrThrow(), value.duration)
                    }

                    context.sender().sendMessage("Fetched ${fetchedArtifacts.size} artifacts in ${String.format("%.3f", totalDuration.inWholeMilliseconds / 1000.0)} seconds")
                    val maxArtifactIdLength = fetchedArtifacts.keys.maxOf { it.length }
                    for ((artifactId, value) in fetchedArtifacts) {
                        context.sender().sendMessage(
                            String.format(
                                "  - %-${maxArtifactIdLength}s %8.3f seconds",
                                artifactId,
                                value.duration.inWholeMilliseconds / 1000.0
                            )
                        )
                    }
                }
            }
        }

        commandManager.buildAndRegister("artifact") {
            literal("fetch")
            required("artifact", artifactParser())

            handler { context ->
                val artifact: ArtifactImpl<*, *, *, *, *, *> = context["artifact"]

                controller.coroutineScope.launch(Dispatchers.IO) {
                    val duration = measureTime {
                        artifact.fetch().getOrElse {
                            context.sender().sendMessage("Failed to fetch artifact ${artifact.id}: ${it::class.simpleName} ${it.message ?: ""}")
                            return@launch
                        }
                    }
                    context.sender().sendMessage("Fetched artifact ${artifact.id} in $duration")
                }
            }
        }

        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("update")
            required("artifact", artifactParser())

            handler { context ->
                val artifact: ArtifactImpl<*, *, *, *, *, *> = context["artifact"]

                controller.coroutineScope.launch(Dispatchers.IO) {
                    @Suppress("UNCHECKED_CAST")
                    artifact as Artifact<*, *, ArtifactFilter, *, *, ArtifactVersion>

                    val lastFetched = artifact.data.fetched
                    if (Duration.between(lastFetched, Instant.now()) > Duration.of(1, ChronoUnit.HOURS)) {
                        val duration = measureTime {
                            artifact.fetch().getOrElse {
                                context.sender().sendMessage("Failed to fetch artifact ${artifact.id}: ${it::class.simpleName} ${it.message ?: ""}")
                            }
                        }
                        context.sender().sendMessage("Fetched artifact ${artifact.id} in $duration")
                    }

                    val updatedTags = mutableSetOf<String>()
                    for ((tagId, tag) in artifact.tags) {
                        val latestVersion = artifact.latestVersion(tag.filter)
                        if (latestVersion != null && tag.version == latestVersion) {
                            continue
                        }

                        val change = artifact.updateTag(tagId).getOrElse {
                            context.sender().sendMessage("Failed to update tag '$tagId' of the artifact ${artifact.id}")
                            continue
                        }
                        context.sender().sendMessage("Updated tag '$tagId' of the artifact ${artifact.id}: ${change.from} -> ${change.to}")
                        updatedTags.add(tagId)
                    }
                    if (updatedTags.isNotEmpty()) {
                        context.sender().sendMessage("Updated ${updatedTags.size} tags of artifact ${artifact.id}")
                    } else {
                        context.sender().sendMessage("All tags of artifact ${artifact.id} are up to date")
                    }
                }
            }
        }

        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("update")
            required("artifact", artifactParser())
            required("tag", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: ArtifactImpl<*, *, *, *, *, *> = context["artifact"]
                    artifact.tags.keys
                }
            }

            handler { context ->
                val artifact: ArtifactImpl<*, *, *, *, *, *> = context["artifact"]

                val tagId: String = context["tag"]
                val tag = artifact.tags[tagId] ?: run {
                    context.sender().sendMessage("No tag with the id '$tagId' exists for the artifact ${artifact.id}")
                    return@handler
                }

                controller.coroutineScope.launch(Dispatchers.IO) {
                    @Suppress("UNCHECKED_CAST")
                    artifact as Artifact<*, *, ArtifactFilter, *, *, ArtifactVersion>

                    val lastFetched = artifact.data.fetched
                    if (Duration.between(lastFetched, Instant.now()) > Duration.of(1, ChronoUnit.HOURS)) {
                        val duration = measureTime {
                            artifact.fetch().getOrElse {
                                context.sender().sendMessage("Failed to fetch artifact ${artifact.id}: ${it::class.simpleName} ${it.message ?: ""}")
                            }
                        }
                        context.sender().sendMessage("Fetched artifact ${artifact.id} in $duration")
                    }

                    val latestVersion = artifact.latestVersion(tag.filter)
                    if (latestVersion != null && tag.version == latestVersion) {
                        context.sender().sendMessage("The tag $tagId of the artifact ${artifact.id} is already up to date.")
                        return@launch
                    }

                    val change = artifact.updateTag(tagId).getOrElse {
                        context.sender().sendMessage("Failed to update tag '$tagId' of the artifact ${artifact.id}")
                        return@launch
                    }
                    context.sender().sendMessage("Updated tag '$tagId' of the artifact ${artifact.id}: ${change.from} -> ${change.to}")
                }
            }
        }

        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("delete")
            required("artifact", artifactParser())
            required("tag", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: ArtifactImpl<*, *, *, *, *, *> = context["artifact"]
                    artifact.tags.keys
                }
            }

            handler { context ->
                val artifact: ArtifactImpl<*, *, *, *, *, *> = context["artifact"]
                val tagId: String = context["tag"]

                val tag = artifact.deleteTag(tagId)
                if (tag == null) {
                    context.sender().sendMessage("No tag with the id '$tagId' exists for the artifact ${artifact.id}")
                    return@handler
                }

                context.sender().sendMessage("Deleted tag '$tagId' of the artifact ${artifact.id} (${tag.version})")
            }
        }

        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("list")
            required("artifact", artifactParser())

            handler { context ->
                val artifact: ArtifactImpl<*, *, *, *, *, *> = context["artifact"]

                val tags = artifact.tags
                context.sender().sendMessage("Artifact $artifact has ${tags.size} tags: \n${tags.entries.joinToString("\n") { "  - ${it.key} @ ${it.value.version}" }}")
            }
        }
    }
}
