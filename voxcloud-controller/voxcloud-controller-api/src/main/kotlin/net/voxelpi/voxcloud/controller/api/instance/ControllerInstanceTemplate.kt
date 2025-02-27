package net.voxelpi.voxcloud.controller.api.instance

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.TagSetState
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant

public interface ControllerInstanceTemplate {

    /**
     * The id of the template.
     */
    public val id: String

    /**
     * The name of the template.
     */
    public val name: String

    /**
     * The properties of the template.
     */
    public val properties: PropertyMapState

    /**
     * The tags of the template.
     */
    public val tags: TagSetState

    /**
     * The platform of the template.
     */
    public val platform: InstancePlatform

    /**
     * The application of the template.
     */
    public val application: ArtifactVariant<*>

    /**
     * All addons of the template.
     */
    public val addons: List<ArtifactVariant<*>>

    /**
     * The includes of the template.
     */
    public val includes: List<String>
}
