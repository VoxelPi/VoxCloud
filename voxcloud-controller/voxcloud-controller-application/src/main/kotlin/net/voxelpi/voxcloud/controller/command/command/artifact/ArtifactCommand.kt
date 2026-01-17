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
import net.voxelpi.voxcloud.controller.command.parser.artifactTagParser
import org.incendo.cloud.kotlin.extension.argumentDescription
import org.incendo.cloud.kotlin.extension.buildAndRegister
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

            flag("artifact", arrayOf("a"), argumentDescription("The artifact that should be fetched")) {
                withComponent(artifactParser()).asRepeatable()
            }
            flag("trace", arrayOf("t"), argumentDescription("Track individual artifact fetch durations"))
            flag("force", arrayOf("f"), argumentDescription("Ignore results from recent fetches"))

            handler { context ->
                controller.coroutineScope.launch(Dispatchers.IO) {
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]
                    val artifacts = context.flags().getAll<ArtifactImpl<*, *, *, *, *, *>>("artifact").associateBy { it.id }.toMutableMap()
                    val trace = context.flags().isPresent("trace")
                    val force = context.flags().isPresent("force")

                    // Get which artifacts should be fetched.
                    if (artifacts.isEmpty()) {
                        artifacts += artifactService.artifacts
                    }

                    // Launch all requests in parallel.
                    val (results, totalDuration) = measureTimedValue {
                        artifacts.values.map { artifact ->
                            async {
                                artifact.id to measureTimedValue {
                                    if (force || Duration.between(artifact.data.fetched, Instant.now()) > Duration.of(1, ChronoUnit.HOURS)) {
                                        artifact.fetch()
                                    } else {
                                        null
                                    }
                                }
                            }
                        }.awaitAll().toMap()
                    }

                    // Check if all requests could be completed successfully.
                    results.entries.find { it.value.value?.isFailure == true }?.let { (artifactId, value) ->
                        val (result, _) = value
                        result!!.onFailure {
                            context.sender().sendMessage("Failed to fetch artifact ${artifactId}: ${it::class.simpleName} ${it.message}")
                        }
                    }
                    val fetchedArtifacts = results
                        .mapValues { (_, value) ->
                            TimedValue(value.value?.getOrThrow(), value.duration)
                        }
                        .filter { it.value.value != null }

                    context.sender().sendMessage("Fetched ${fetchedArtifacts.size} artifacts in ${String.format("%.3f", totalDuration.inWholeMilliseconds / 1000.0)} seconds")

                    if (trace && fetchedArtifacts.isNotEmpty()) {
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
            required("tag", artifactTagParser())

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
            required("tag", artifactTagParser())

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
