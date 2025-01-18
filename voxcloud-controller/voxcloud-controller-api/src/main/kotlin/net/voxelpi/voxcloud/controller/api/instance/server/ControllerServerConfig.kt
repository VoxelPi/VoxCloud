package net.voxelpi.voxcloud.controller.api.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceConfig

public interface ControllerServerConfig : ControllerInstanceConfig {

    public val persistent: Boolean

    override val platform: InstancePlatform.Server
        get() = application.artifact.platform as InstancePlatform.Server

    @JvmRecord
    public data class Template(
        override val id: CloudId,
        override val tags: Set<String>,
        override val template: ControllerServerTemplate,
    ) : ControllerInstanceConfig.Template, ControllerServerConfig {

        override val persistent: Boolean
            get() = template.persistent
    }

    @JvmRecord
    public data class Standalone(
        override val id: CloudId,
        override val tags: Set<String>,
        override val persistent: Boolean,
        override val platform: InstancePlatform.Server,
        override val application: ArtifactVariant<*>,
        override val addons: List<ArtifactVariant<*>>,
        override val includes: List<String>,
    ) : ControllerInstanceConfig.Standalone, ControllerServerConfig
}
