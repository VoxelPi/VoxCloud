package net.voxelpi.voxcloud.controller.artifact.source.modrinth

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.artifact.ArtifactImpl

typealias ModrinthArtifact = ArtifactImpl<ModrinthArtifactConfig, ModrinthArtifactCatalog, ModrinthArtifactFilter, ModrinthArtifactFileMeta, ModrinthArtifactSource, ModrinthArtifactVersion>

typealias ModrinthArtifactTag = ArtifactTag<ModrinthArtifactFilter, ModrinthArtifactVersion>
