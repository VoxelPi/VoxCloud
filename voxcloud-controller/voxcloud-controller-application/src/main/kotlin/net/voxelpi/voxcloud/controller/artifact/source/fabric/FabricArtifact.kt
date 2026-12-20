package net.voxelpi.voxcloud.controller.artifact.source.fabric

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.artifact.ArtifactImpl

typealias FabricArtifactConfiguredSource = ArtifactConfiguredSource<FabricArtifactConfig, FabricArtifactCatalogState, FabricArtifactFilter, FabricArtifactInstallationMeta, FabricArtifactSource, FabricArtifactVersion>

typealias FabricArtifact = ArtifactImpl<FabricArtifactCatalogState, FabricArtifactFilter, FabricArtifactInstallationMeta, FabricArtifactConfiguredSource, FabricArtifactVersion>

typealias FabricArtifactTag = ArtifactTag<FabricArtifactFilter, FabricArtifactVersion>
