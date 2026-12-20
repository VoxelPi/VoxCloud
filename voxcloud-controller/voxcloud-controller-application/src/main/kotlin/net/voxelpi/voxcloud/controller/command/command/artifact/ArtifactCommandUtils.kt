package net.voxelpi.voxcloud.controller.command.command.artifact

import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion
import net.voxelpi.voxcloud.controller.command.CloudCommandSender
import org.incendo.cloud.context.CommandContext
import kotlin.io.path.name
import kotlin.time.measureTimedValue

internal suspend fun <F : ArtifactFilter, V : ArtifactVersion> commandCreateTag(
    context: CommandContext<CloudCommandSender>,
    artifact: Artifact<*, F, *, *, V>,
    tagId: String,
    filter: F,
) {
    val version = artifact.newestKnownVersion(filter) ?: run {
        context.sender().sendMessage("No version exists for the given filter")
        return
    }

    commandCreateTagWithVersion(context, artifact, tagId, filter, version)
}

internal suspend fun <F : ArtifactFilter, V : ArtifactVersion> commandCreateTagWithVersion(
    context: CommandContext<CloudCommandSender>,
    artifact: Artifact<*, F, *, *, V>,
    tagId: String,
    filter: F,
    version: V,
) {
    // Install artifact if necessary.
    if (version !in artifact.repository) {
        val (value, duration) = measureTimedValue {
            artifact.repository.install(version).getOrElse {
                context.sender().sendMessage("Failed to install version $version of artifact ${artifact.id}: ${it::class.simpleName} ${it.message ?: ""}")
                return
            }
        }
        context.sender().sendMessage("Installed artifact ${value.path.name} in $duration")
    }

    val _ = artifact.tags.create(tagId, filter, version).getOrElse {
        context.sender().sendMessage("Failed to create tag '$tagId' for artifact ${artifact.id}: ${it::class.simpleName} ${it.message ?: ""}")
        return
    }
    context.sender().sendMessage("You have created the tag '$tagId' for the artifact ${artifact.id} @ $version")
}
