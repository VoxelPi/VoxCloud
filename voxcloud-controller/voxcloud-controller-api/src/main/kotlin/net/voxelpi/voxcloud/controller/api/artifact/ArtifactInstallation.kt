package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion
import java.nio.file.Path

@JvmRecord
public data class ArtifactInstallation(
    val artifact: Artifact<*, *, *, *, *, *>,
    val tag: ArtifactTag<*, *>,
    val version: ArtifactVersion,
    val path: Path,
)
