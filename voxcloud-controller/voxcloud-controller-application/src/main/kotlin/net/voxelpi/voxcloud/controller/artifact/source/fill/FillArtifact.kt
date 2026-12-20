package net.voxelpi.voxcloud.controller.artifact.source.fill

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.artifact.ArtifactImpl

typealias FillArtifactConfiguredSource = ArtifactConfiguredSource<FillArtifactConfig, FillArtifactCatalogState, FillArtifactFilter, FillArtifactInstallationMeta, FillArtifactSource, FillArtifactVersion>

typealias FillArtifact = ArtifactImpl<FillArtifactCatalogState, FillArtifactFilter, FillArtifactInstallationMeta, FillArtifactConfiguredSource, FillArtifactVersion>

typealias FillArtifactTag = ArtifactTag<FillArtifactFilter, FillArtifactVersion>
