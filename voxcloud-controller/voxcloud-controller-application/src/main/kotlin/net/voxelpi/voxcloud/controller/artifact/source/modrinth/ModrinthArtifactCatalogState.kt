package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import net.voxelpi.voxcloud.controller.api.artifact.catalog.ArtifactCatalogState
import net.voxelpi.voxcloud.controller.util.ModrinthAPI

@JvmRecord
data class ModrinthArtifactCatalogState(
    val project: ModrinthAPI.ProjectInfo,
    val versions: Map<String, ModrinthAPI.VersionInfo>,
) : ArtifactCatalogState
