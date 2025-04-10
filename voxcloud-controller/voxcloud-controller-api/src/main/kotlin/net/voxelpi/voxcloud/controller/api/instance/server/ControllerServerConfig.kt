package net.voxelpi.voxcloud.controller.api.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.TagSetState
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceConfig

public interface ControllerServerConfig : ControllerInstanceConfig {

    public val persistent: Boolean

    override val platform: InstancePlatform.Server
        get() = application.artifact.platform as InstancePlatform.Server

    public val startOnLoad: Boolean

    @JvmRecord
    public data class Template(
        override val id: CloudId,
        override val template: ControllerServerTemplate,
        override val persistent: Boolean,
        val startOnLoadOverride: Boolean? = null,
    ) : ControllerInstanceConfig.Template, ControllerServerConfig {

        override val properties: PropertyMapState
            get() = template.properties

        override val tags: TagSetState
            get() = template.tags

        override val startOnLoad: Boolean
            get() = startOnLoadOverride ?: template.startOnLoad
    }

    @JvmRecord
    public data class Standalone(
        override val id: CloudId,
        override val properties: PropertyMapState,
        override val tags: TagSetState,
        override val persistent: Boolean,
        override val startOnLoad: Boolean,
        override val platform: InstancePlatform.Server,
        override val application: ArtifactVariant<*>,
        override val addons: List<ArtifactVariant<*>>,
        override val includes: List<String>,
    ) : ControllerInstanceConfig.Standalone, ControllerServerConfig
}
