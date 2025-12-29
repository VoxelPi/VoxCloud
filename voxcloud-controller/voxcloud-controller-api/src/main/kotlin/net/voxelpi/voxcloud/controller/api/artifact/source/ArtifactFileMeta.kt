package net.voxelpi.voxcloud.controller.api.artifact.source

public interface ArtifactFileMeta<V : ArtifactVersion> {

    public fun artifactFileVersion(): V
}
