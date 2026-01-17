package net.voxelpi.voxcloud.controller.api.artifact.source

import com.google.gson.reflect.TypeToken
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDefinition
import java.nio.file.Path
import java.time.Instant
import kotlin.reflect.KType

public abstract class ArtifactSource<C : ArtifactConfig, D : ArtifactData, F : ArtifactFilter, M : ArtifactFileMeta<V>, V : ArtifactVersion>(
    public val id: String,
    public val artifactType: KType,
) {

    public abstract val definitionTypeToken: TypeToken<ArtifactDefinition<C>>

    public abstract val dataSnapshotTypeToken: TypeToken<ArtifactDataSnapshot<D>>

    public abstract val filterTypeToken: TypeToken<F>

    public abstract val fileMetaTypeToken: TypeToken<M>

    public abstract val versionTypeToken: TypeToken<V>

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

    public abstract fun isVersionAvailable(config: C, data: D, version: V): Boolean

    public abstract fun isVersionAccepted(config: C, data: D, filter: F, version: V): Boolean

    public abstract fun laterVersion(config: C, data: D, version1: V, version2: V): V

    public fun laterVersionOrNull(config: C, data: D, version1: V?, version2: V?): V? {
        return when {
            version1 != null && version2 != null -> laterVersion(config, data, version1, version2)
            version1 != null -> version1
            version2 != null -> version2
            else -> null
        }
    }

    public abstract fun latestInstalledVersion(config: C, data: D, versions: Map<V, ArtifactFileData<M>>, filter: F): V?

    public abstract fun latestAvailableVersion(config: C, data: D, filter: F): V?
}
