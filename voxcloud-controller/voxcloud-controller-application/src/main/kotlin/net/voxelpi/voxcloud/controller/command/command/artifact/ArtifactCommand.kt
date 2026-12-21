package net.voxelpi.voxcloud.controller.command.command.artifact

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConsumer
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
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
                    val artifacts = context.flags().getAll<ArtifactImpl<*, *, *, *, *>>("artifact").associateBy { it.id }.toMutableMap()
                    val trace = context.flags().isPresent("trace")
                    val force = context.flags().isPresent("force")

                    // Get which artifacts should be fetched.
                    if (artifacts.isEmpty()) {
                        artifacts += artifactService.artifacts
                    }

                    // Launch all requests in parallel.
                    (val results = value, val totalDuration = duration) = measureTimedValue {
                        artifacts.values.map { artifact ->
                            async {
                                artifact.id to measureTimedValue {
                                    if (force || Duration.between(artifact.catalog.fetched, Instant.now()) > Duration.of(1, ChronoUnit.HOURS)) {
                                        artifact.catalog.fetch()
                                    } else {
                                        null
                                    }
                                }
                            }
                        }.awaitAll().toMap()
                    }

                    // Check if all requests could be completed successfully.
                    results.entries.find { it.value.value?.isFailure == true }?.let { [artifactId, value] ->
                        value.value!!.onFailure {
                            context.sender().sendMessage("Failed to fetch artifact ${artifactId}: ${it::class.simpleName} ${it.message}")
                        }
                    }
                    val fetchedArtifacts = results
                        .mapValues { [_, value] ->
                            TimedValue(value.value?.getOrThrow(), value.duration)
                        }
                        .filter { it.value.value != null }

                    context.sender().sendMessage("Fetched ${fetchedArtifacts.size} artifacts in ${String.format("%.3f", totalDuration.inWholeMilliseconds / 1000.0)} seconds")

                    if (trace && fetchedArtifacts.isNotEmpty()) {
                        val maxArtifactIdLength = fetchedArtifacts.keys.maxOf { it.length }
                        for ([artifactId, value] in fetchedArtifacts) {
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
            literal("update")
            required("artifact", artifactParser())

            flag("tag", arrayOf("t"), argumentDescription("The tag that should be fetched")) {
                withComponent(artifactTagParser()).asRepeatable()
            }
            flag("force", arrayOf("f"), argumentDescription("Force a fetch, even if the artifact was recently fetched"))

            handler { context ->
                val artifact: ArtifactImpl<*, *, *, *, *> = context["artifact"]
                val tags = context.flags().getAll<String>("tag").toMutableSet()
                val force = context.flags().isPresent("force")

                controller.coroutineScope.launch(Dispatchers.IO) {
                    @Suppress("UNCHECKED_CAST")
                    artifact as Artifact<*, ArtifactFilter, *, *, ArtifactVersion>

                    // Fetch artifact if necessary or requested.
                    if (force || Duration.between(artifact.catalog.fetched, Instant.now()) > Duration.of(1, ChronoUnit.HOURS)) {
                        run {
                            val duration = measureTime {
                                val _ = artifact.catalog.fetch().getOrElse {
                                    context.sender().sendMessage("Failed to fetch artifact ${artifact.id}: ${it::class.simpleName} ${it.message ?: ""}")
                                    return@run
                                }
                            }
                            context.sender().sendMessage("Fetched artifact ${artifact.id} in $duration")
                        }
                    }

                    // Get which tags should be updated.
                    if (tags.isEmpty()) {
                        tags += artifact.tags.tags.keys
                    }

                    // Update requested tags.
                    val updatedTags = mutableSetOf<String>()
                    for ([tagId, tag] in artifact.tags.tags.filter { it.key in tags }) {
                        if (tagId !in artifact.tags) {
                            context.sender().sendMessage("Unknown tag '$tag' of artifact ${artifact.id}")
                            continue
                        }

                        val latestVersion = artifact.newestKnownVersion(tag.filter)
                        if (latestVersion != null && tag.version == latestVersion) {
                            continue
                        }

                        (val from, val to) = artifact.tags.update(tagId).getOrElse {
                            context.sender().sendMessage("Failed to update tag '$tagId' of the artifact ${artifact.id}")
                            continue
                        }
                        context.sender().sendMessage("Updated tag '$tagId' of the artifact ${artifact.id}: $from -> $to")
                        updatedTags.add(tagId)
                    }
                    if (updatedTags.isNotEmpty()) {
                        context.sender().sendMessage("Updated ${updatedTags.size} tags of artifact ${artifact.id}")
                    } else {
                        context.sender().sendMessage("All selected tags of artifact ${artifact.id} are up to date")
                    }
                }
            }
        }

        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("delete")
            required("artifact", artifactParser())
            required("tag", artifactTagParser())

            handler { context ->
                val artifact: ArtifactImpl<*, *, *, *, *> = context["artifact"]
                val tagId: String = context["tag"]

                controller.coroutineScope.launch(Dispatchers.IO) {
                    val tag = artifact.tags.delete(tagId).getOrElse {
                        context.sender().sendMessage("Failed to delete tag '$tagId' of the artifact ${artifact.id}: ${it::class.simpleName} ${it.message ?: ""}")
                        return@launch
                    }
                    if (tag == null) {
                        context.sender().sendMessage("No tag with the id '$tagId' exists for the artifact ${artifact.id}")
                        return@launch
                    }

                    context.sender().sendMessage("Deleted tag '$tagId' of the artifact ${artifact.id} (${tag.version})")
                }
            }
        }

        commandManager.buildAndRegister("artifact") {
            literal("info")
            required("artifact", artifactParser())

            handler { context ->
                val artifact: ArtifactImpl<*, *, *, *, *> = context["artifact"]

                val tags = artifact.tags.tags
                context.sender().sendMessage("Artifact ${artifact.id} has ${tags.size} tags:")
                for ([tagId, tag] in tags) {
                    context.sender().sendMessage("  - $tagId @ ${tag.version}")
                }
            }
        }

        commandManager.buildAndRegister("artifact") {
            literal("repository")
            required("artifact", artifactParser())
            literal("versions")

            handler { context ->
                val artifact: ArtifactImpl<*, *, *, *, *> = context["artifact"]

                val installedVersions = artifact.repository.content
                context.sender().sendMessage("The repository of '${artifact.id}' contains ${installedVersions.size} versions:")
                for ([version, installation] in installedVersions) {
                    val tags = artifact.tags.tags.filterValues { it.version == version }.keys

                    context.sender().sendMessage("  - $version [${tags.joinToString(", ") { "@$it" }}] (${installation.installedAt})")
                }
            }
        }

        commandManager.buildAndRegister("artifact") {
            literal("repository")
            required("artifact", artifactParser())

            handler { context ->
                val artifact: ArtifactImpl<*, *, *, *, *> = context["artifact"]

                val installedVersions = artifact.repository.versions
                context.sender().sendMessage("The repository of '${artifact.id}' contains ${installedVersions.size} versions:")
                val usages = artifact.collectUsage()

                for (version in installedVersions) {
                    val usages = usages.filter { it.version == version }.joinToString(", ") { usage ->
                        when (val consumer = usage.consumer) {
                            is ArtifactConsumer.ProxyInstance -> "PROXY"
                            ArtifactConsumer.ProxyTemplate -> "PROXY TEMPLATE"
                            is ArtifactConsumer.ServerInstance -> "SERVER ${consumer.id}"
                            is ArtifactConsumer.ServerTemplate -> "SERVER TEMPLATE ${consumer.id}"
                            is ArtifactConsumer.Tag -> "TAG ${consumer.id}"
                        }
                    }

                    context.sender().sendMessage("  - $version: $usages")
                }
            }

            registerCopy("info") {}
        }

        commandManager.buildAndRegister("artifact") {
            literal("repository")
            required("artifact", artifactParser())
            literal("purge")

            handler { context ->
                controller.coroutineScope.launch(Dispatchers.IO) {
                    val artifact: ArtifactImpl<*, *, *, *, *> = context["artifact"]

                    val removedVersions = artifact.purge().getOrElse {
                        context.sender().sendMessage("Failed to purge artifact: $it")
                        return@launch
                    }
                    context.sender().sendMessage("Removed ${removedVersions.size} version(s) of artifact ${artifact.id}")
                }
            }
        }
    }
}
