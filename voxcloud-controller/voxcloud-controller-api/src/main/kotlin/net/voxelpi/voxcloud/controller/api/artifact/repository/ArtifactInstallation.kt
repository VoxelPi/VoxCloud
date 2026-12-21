package net.voxelpi.voxcloud.controller.api.artifact.repository

import java.nio.file.Path
import java.time.Instant

@JvmRecord
public data class ArtifactInstallation<M : ArtifactInstallationMeta<*>>(
    val path: Path,
    val installedAt: Instant,
    val sha256: String,
    val meta: M,
)
