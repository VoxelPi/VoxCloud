package net.voxelpi.voxcloud.controller.instance

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant

interface ControllerInstanceTemplate {

    /**
     * The id of the template.
     */
    val id: String

    /**
     * The name of the template.
     */
    val name: String

    /**
     * The platform of the template.
     */
    val platform: InstancePlatform

    /**
     * The application of the template.
     */
    val application: ArtifactVariant<*>

    /**
     * All addons of the template.
     */
    val addons: List<ArtifactVariant<*>>
        get() = emptyList() // TODO: Actually use artifacts.

    /**
     * The includes of the template.
     */
    val includes: List<String>
}
