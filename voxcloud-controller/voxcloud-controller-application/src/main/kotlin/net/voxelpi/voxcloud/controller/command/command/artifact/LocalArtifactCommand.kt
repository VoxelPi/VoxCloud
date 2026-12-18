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
import net.voxelpi.voxcloud.controller.command.CloudCommandSender
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import net.voxelpi.voxcloud.controller.command.parser.typedArtifactParser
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
            required("artifact", typedArtifactParser<CloudCommandSender, LocalArtifact>())

            required("variant", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: LocalArtifact = context["artifact"]

                    artifact.catalog.state.variants.keys
                }
            }
            required("version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: LocalArtifact = context["artifact"]

                    val variantId: String = context["variant"]
                    val variant = artifact.catalog.state.variants[variantId]
                        ?: return@blockingStrings emptyList()

                    variant.versions.keys
                }
            }

            handler { context ->
                val artifact: LocalArtifact = context["artifact"]

                val variantId: String = context["variant"]
                val variant = artifact.catalog.state.variants[variantId] ?: run {
                    context.sender().sendMessage("Unknown variant '$variantId' for artifact ${artifact.id}")
                    return@handler
                }

                val versionId: String = context["version"]
                if (versionId !in variant.versions) {
                    context.sender().sendMessage("Unknown version '$versionId' for variant '$variantId' of artifact ${artifact.id}")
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

            optional("artifact", typedArtifactParser<CloudCommandSender, LocalArtifact>())
            optional("variant", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: LocalArtifact = context["artifact"]
                    artifact.catalog.state.variants.keys
                }
            }

            handler { context ->
                val filterArtifact: LocalArtifact? = context.getOrNull("artifact")
                val filterVariantId: String? = context.getOrNull("variant")

                application.coroutineScope.launch(Dispatchers.IO) {
                    val artifactService = context[CloudCommandManager.ARTIFACT_SERVICE_KEY]

                    val artifacts: Collection<LocalArtifact> = if (filterArtifact != null) listOf(filterArtifact) else artifactService.artifactsWithSource(LocalArtifactSource::class).values
                    val installedArtifactFiles = mutableListOf<ArtifactFileData<LocalArtifactFileMeta>>()
                    val duration = measureTime {
                        for (artifact: LocalArtifact in artifacts) {
                            for ((variantId, variant) in artifact.catalog.state.variants) {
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
                    context.sender().sendMessage("Installed a total of ${installedArtifactFiles.size} files for ${artifacts.size} artifacts in $duration")
                }
            }
        }

        // Create tag.
        commandManager.buildAndRegister("artifact") {
            literal("tag")
            literal("create")
            literal("local")

            required("artifact", typedArtifactParser<CloudCommandSender, LocalArtifact>())
            required("tag", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: LocalArtifact = context["artifact"]
                    artifact.tags.keys
                }
            }
            required("variant", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: LocalArtifact = context["artifact"]

                    artifact.catalog.state.variants.keys
                }
            }

            handler { context ->
                val artifact: LocalArtifact = context["artifact"]

                val tagId: String = context["tag"]

                val variantId: String = context["variant"]
                if (variantId !in artifact.catalog.state.variants) {
                    context.sender().sendMessage("Unknown variant '$variantId' for artifact ${artifact.id}")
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

            required("artifact", typedArtifactParser<CloudCommandSender, LocalArtifact>())
            required("tag", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: LocalArtifact = context["artifact"]
                    artifact.tags.keys
                }
            }
            required("version", stringParser()) {
                suggestionProvider = SuggestionProvider.blockingStrings { context, _ ->
                    val artifact: LocalArtifact = context["artifact"]

                    val tagId: String = context["tag"]
                    val tag: LocalArtifactTag = artifact.tags[tagId]
                        ?: return@blockingStrings emptyList()

                    val variant = artifact.catalog.state.variants[tag.filter.variant]
                        ?: return@blockingStrings emptyList()

                    variant.versions.keys
                }
            }

            handler { context ->
                val artifact: LocalArtifact = context["artifact"]

                val tagId: String = context["tag"]
                val tag: LocalArtifactTag = artifact.tags[tagId] ?: run {
                    context.sender().sendMessage("Unknown tag '$tagId' for artifact ${artifact.id}")
                    return@handler
                }

                val variant = artifact.catalog.state.variants[tag.filter.variant] ?: run {
                    context.sender().sendMessage("Unknown variant '${tag.filter.variant}' for artifact ${artifact.id}")
                    return@handler
                }

                val versionId: String = context["version"]
                if (versionId !in variant.versions) {
                    context.sender().sendMessage("Unknown version '$versionId' for variant '$tag.filter.variant' of artifact ${artifact.id}")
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
