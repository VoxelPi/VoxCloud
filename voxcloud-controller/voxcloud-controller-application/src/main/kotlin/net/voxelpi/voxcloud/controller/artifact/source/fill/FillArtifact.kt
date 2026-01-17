package net.voxelpi.voxcloud.controller.artifact.source.fill

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.artifact.ArtifactImpl

typealias FillArtifact = ArtifactImpl<FillArtifactConfig, FillArtifactData, FillArtifactFilter, FillArtifactFileMeta, FillArtifactSource, FillArtifactVersion>

typealias FillArtifactTag = ArtifactTag<FillArtifactFilter, FillArtifactVersion>
