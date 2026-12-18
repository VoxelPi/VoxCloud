package net.voxelpi.voxcloud.controller.artifact.source.local

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.artifact.ArtifactImpl

typealias LocalArtifact = ArtifactImpl<LocalArtifactConfig, LocalArtifactCatalog, LocalArtifactFilter, LocalArtifactFileMeta, LocalArtifactSource, LocalArtifactVersion>

typealias LocalArtifactTag = ArtifactTag<LocalArtifactFilter, LocalArtifactVersion>
