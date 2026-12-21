package net.voxelpi.voxcloud.controller.api.artifact.repository

import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion

public interface ArtifactInstallationMeta<V : ArtifactVersion> {

    public fun artifactFileVersion(): V
}
