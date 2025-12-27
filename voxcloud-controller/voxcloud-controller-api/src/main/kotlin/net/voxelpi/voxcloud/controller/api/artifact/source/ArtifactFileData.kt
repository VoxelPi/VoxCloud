package net.voxelpi.voxcloud.controller.api.artifact.source

import java.nio.file.Path
import java.time.Instant

@JvmRecord
public data class ArtifactFileData<M : ArtifactFileMeta<*>>(
    val path: Path,
    val installedAt: Instant,
    val sha256: String,
    val meta: M,
)
