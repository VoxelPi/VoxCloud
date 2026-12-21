package net.voxelpi.voxcloud.controller.artifact.source.fill

import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.util.FIllDownloadsAPI

@JvmRecord
data class FillArtifactCatalogState(
    val versions: Map<String, FIllDownloadsAPI.ProjectVersionInfo>,
    val builds: Map<String, Map<Int, FIllDownloadsAPI.ProjectVersionBuild>>,
) : ArtifactCatalogState
