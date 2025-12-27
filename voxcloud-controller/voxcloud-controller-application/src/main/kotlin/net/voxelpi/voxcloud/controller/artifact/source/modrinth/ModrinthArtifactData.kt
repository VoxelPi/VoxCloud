package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactData
import net.voxelpi.voxcloud.controller.util.ModrinthAPI

@JvmRecord
data class ModrinthArtifactData(
    val project: ModrinthAPI.ProjectInfo,
    val versions: Map<String, ModrinthAPI.VersionInfo>,
) : ArtifactData
