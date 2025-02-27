package net.voxelpi.voxcloud.controller.api.instance

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.TagSetState
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant

/**
 * The configuration of a controller instance.
 */
public interface ControllerInstanceConfig {

    /**
     * The id of the instance.
     */
    public val id: CloudId

    /**
     * The properties of the instance.
     */
    public val properties: PropertyMapState

    /**
     * The tags of the instance.
     */
    public val tags: TagSetState

    /**
     * The application used by the instance.
     */
    public val application: ArtifactVariant<*>

    /**
     * The addons of the instance.
     */
    public val addons: List<ArtifactVariant<*>>

    /**
     * The includes of the instance.
     */
    public val includes: List<String>

    /**
     * The platform of the instance.
     */
    public val platform: InstancePlatform
        get() = application.artifact.platform

    public interface Template : ControllerInstanceConfig {

        /**
         * The template used for the instance.
         */
        public val template: ControllerInstanceTemplate

        override val application: ArtifactVariant<*>
            get() = template.application

        override val addons: List<ArtifactVariant<*>>
            get() = template.addons

        override val includes: List<String>
            get() = template.includes
    }

    public interface Standalone : ControllerInstanceConfig
}
