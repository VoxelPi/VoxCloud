package net.voxelpi.voxcloud.controller.artifact.source.fill

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactCatalog
import net.voxelpi.voxcloud.controller.util.FIllDownloadsAPI

@JvmRecord
data class FillArtifactCatalog(
    val versions: Map<String, FIllDownloadsAPI.ProjectVersionInfo>,
    val builds: Map<String, Map<Int, FIllDownloadsAPI.ProjectVersionBuild>>,
) : ArtifactCatalog
