package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion
import java.nio.file.Path

@JvmRecord
public data class ArtifactInstallation(
    val artifact: String,
    val tag: String,
    val version: ArtifactVersion,
    val path: Path,
)
