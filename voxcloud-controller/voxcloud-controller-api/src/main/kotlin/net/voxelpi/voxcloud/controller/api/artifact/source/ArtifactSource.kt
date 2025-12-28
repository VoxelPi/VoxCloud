package net.voxelpi.voxcloud.controller.api.artifact.source

import com.google.gson.reflect.TypeToken
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import java.nio.file.Path
import java.time.Instant

public abstract class ArtifactSource<C : ArtifactConfig, D : ArtifactData, F : ArtifactFilter, M : ArtifactFileMeta<V>, V : ArtifactVersion>(
    public val id: String,
) {

    public abstract val definitionTypeToken: TypeToken<ArtifactDefinition<C>>

    public abstract val dataSnapshotTypeToken: TypeToken<ArtifactDataSnapshot<D>>

    public abstract val tagsTypeToken: TypeToken<Map<String, ArtifactTag<F, V>>>

    public abstract val fileDataTypeToken: TypeToken<ArtifactFileData<M>>

    public abstract val fileMetaTypeToken: TypeToken<M>

    protected abstract suspend fun fetchArtifactData(config: C, previousData: ArtifactDataSnapshot<D>?, artifactDirectory: Path): Result<D>

    public suspend fun fetchArtifactDataSnapshot(config: C, previousData: ArtifactDataSnapshot<D>?, artifactDirectory: Path): Result<ArtifactDataSnapshot<D>> {
        val data = fetchArtifactData(config, previousData, artifactDirectory).getOrElse { return Result.failure(it) }
        return Result.success(ArtifactDataSnapshot(Instant.now(), data))
    }

    public abstract suspend fun installVersion(
        artifactConfig: C,
        artifactData: D,
        artifactVersion: V,
        repositoryDirectory: Path,
    ): Result<ArtifactFileData<M>>

    public abstract fun supportedPlatforms(config: C, fileMeta: M): Set<InstancePlatform>
}
