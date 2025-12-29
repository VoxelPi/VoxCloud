package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFilter
import net.voxelpi.voxcloud.controller.util.ModrinthAPI

@JvmRecord
data class ModrinthArtifactFilter(
    val platform: InstancePlatform,
    val gameVersion: String,
    val versionType: ModrinthAPI.VersionType,
) : ArtifactFilter
