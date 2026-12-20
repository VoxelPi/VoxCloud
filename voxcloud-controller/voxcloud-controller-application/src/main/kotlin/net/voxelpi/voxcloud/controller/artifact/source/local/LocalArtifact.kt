package net.voxelpi.voxcloud.controller.artifact.source.local

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfiguredSource
import net.voxelpi.voxcloud.controller.artifact.ArtifactImpl

typealias LocalArtifactConfiguredSource = ArtifactConfiguredSource<LocalArtifactConfig, LocalArtifactCatalogState, LocalArtifactFilter, LocalArtifactInstallationMeta, LocalArtifactSource, LocalArtifactVersion>

typealias LocalArtifact = ArtifactImpl<LocalArtifactCatalogState, LocalArtifactFilter, LocalArtifactInstallationMeta, LocalArtifactConfiguredSource, LocalArtifactVersion>

typealias LocalArtifactTag = ArtifactTag<LocalArtifactFilter, LocalArtifactVersion>
