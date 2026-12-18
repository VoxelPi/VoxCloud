package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactCatalog
import net.voxelpi.voxcloud.controller.util.ModrinthAPI

@JvmRecord
data class ModrinthArtifactCatalog(
    val project: ModrinthAPI.ProjectInfo,
    val versions: Map<String, ModrinthAPI.VersionInfo>,
) : ArtifactCatalog
