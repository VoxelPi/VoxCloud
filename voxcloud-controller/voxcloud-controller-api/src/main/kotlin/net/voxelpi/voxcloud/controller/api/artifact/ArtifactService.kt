package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactData
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFileMeta
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactSource
import net.voxelpi.voxcloud.controller.api.artifact.source.ArtifactVersion
import java.nio.file.Path
import kotlin.reflect.KClass

public interface ArtifactService {

    public val artifacts: Map<String, Artifact<*, *, *, *, *, *>>

    public val sources: Map<String, ArtifactSource<*, *, *, *, *>>

    public fun <C : ArtifactConfig, D : ArtifactData, F : ArtifactFilter, M : ArtifactFileMeta<V>, S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> artifactsWithSource(sourceClass: KClass<S>): Map<String, Artifact<C, D, F, M, S, V>>

    public fun copyArtifactToInstance(descriptor: ArtifactDescriptor, destination: Path): Result<ArtifactInstallation>
}

public inline fun <C : ArtifactConfig, D : ArtifactData, F : ArtifactFilter, M : ArtifactFileMeta<V>, reified S : ArtifactSource<C, D, F, M, V>, V : ArtifactVersion> ArtifactService.artifactsWithSource(): Map<String, Artifact<C, D, F, M, S, V>> {
    return artifactsWithSource(S::class)
}
