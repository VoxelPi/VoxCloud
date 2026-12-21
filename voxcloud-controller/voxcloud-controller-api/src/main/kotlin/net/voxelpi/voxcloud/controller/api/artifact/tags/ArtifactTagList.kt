package net.voxelpi.voxcloud.controller.api.artifact.tags

import net.voxelpi.voxcloud.cloud.api.util.Change
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactFilter
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactTag
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVersion

public interface ArtifactTagList<F : ArtifactFilter, V : ArtifactVersion> {

    /**
     * A map of all currently registered tags
     */
    public val tags: Map<String, ArtifactTag<F, V>>

    /**
     * Checks if a tag with the given [id] exists.
     */
    public operator fun contains(id: String): Boolean {
        return tags.containsKey(id)
    }

    /**
     * Returns the tag with the given [id], or `null`, if no such tag exists.
     */
    public operator fun get(id: String): ArtifactTag<F, V>? {
        return tags[id]
    }

    public suspend fun create(tagId: String, filter: F): Result<V>

    public suspend fun create(tagId: String, filter: F, version: V): Result<V>

    public suspend fun update(tagId: String): Result<Change<V>>

    /**
     * Deletes the tag with the given [tagId]. If the tag exists the installed version is returned, otherwise is null returned.
     */
    public suspend fun delete(tagId: String): Result<ArtifactTag<F, V>?>
}
