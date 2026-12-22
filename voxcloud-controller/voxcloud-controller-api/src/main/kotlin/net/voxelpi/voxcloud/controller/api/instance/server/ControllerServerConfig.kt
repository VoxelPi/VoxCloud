package net.voxelpi.voxcloud.controller.api.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDescriptor
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceConfig
import net.voxelpi.voxcloud.controller.api.instance.InstanceDeploymentOptions

public interface ControllerServerConfig : ControllerInstanceConfig {

    public val persistent: Boolean

    override val platform: InstancePlatform.Server

    public val startOnLoad: Boolean

    public val deployment: InstanceDeploymentOptions

    @JvmRecord
    public data class Template(
        override val id: CloudId,
        override val template: ControllerServerTemplate,
        override val persistent: Boolean,
        val startOnLoadOverride: Boolean? = null,
    ) : ControllerInstanceConfig.Template, ControllerServerConfig {

        override val platform: InstancePlatform.Server
            get() = template.platform

        override val properties: PropertyMapState
            get() = template.properties

        override val tags: TagSetState
            get() = template.tags

        override val deployment: InstanceDeploymentOptions
            get() = template.deploymentOptions

        override val startOnLoad: Boolean
            get() = startOnLoadOverride ?: template.startOnLoad
    }

    @JvmRecord
    public data class Standalone(
        override val id: CloudId,
        override val platform: InstancePlatform.Server,
        override val properties: PropertyMapState,
        override val tags: TagSetState,
        override val persistent: Boolean,
        override val startOnLoad: Boolean,
        override val application: ArtifactDescriptor,
        override val addons: List<ArtifactDescriptor>,
        override val includes: List<String>,
        override val deployment: InstanceDeploymentOptions,
    ) : ControllerInstanceConfig.Standalone, ControllerServerConfig
}
