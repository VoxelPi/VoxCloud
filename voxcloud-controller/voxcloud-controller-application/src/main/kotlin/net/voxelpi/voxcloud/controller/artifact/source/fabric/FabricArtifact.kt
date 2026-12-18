package net.voxelpi.voxcloud.controller.artifact.source.fabric

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.artifact.ArtifactImpl

typealias FabricArtifact = ArtifactImpl<FabricArtifactConfig, FabricArtifactCatalog, FabricArtifactFilter, FabricArtifactFileMeta, FabricArtifactSource, FabricArtifactVersion>

typealias FabricArtifactTag = ArtifactTag<FabricArtifactFilter, FabricArtifactVersion>
