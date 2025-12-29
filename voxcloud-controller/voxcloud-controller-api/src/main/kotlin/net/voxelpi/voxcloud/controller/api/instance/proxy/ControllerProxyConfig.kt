package net.voxelpi.voxcloud.controller.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.TagSetState
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDescriptor
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceConfig

public interface ControllerProxyConfig : ControllerInstanceConfig {

    override val platform: InstancePlatform.Proxy

    @JvmRecord
    public data class Template(
        override val id: CloudId,
        override val template: ControllerProxyTemplate,
    ) : ControllerInstanceConfig.Template, ControllerProxyConfig {

        override val platform: InstancePlatform.Proxy
            get() = template.platform

        override val properties: PropertyMapState
            get() = template.properties

        override val tags: TagSetState
            get() = template.tags
    }

    @JvmRecord
    public data class Standalone(
        override val id: CloudId,
        override val platform: InstancePlatform.Proxy,
        override val properties: PropertyMapState,
        override val tags: TagSetState,
        override val application: ArtifactDescriptor,
        override val addons: List<ArtifactDescriptor>,
        override val includes: List<String>,
    ) : ControllerInstanceConfig.Standalone, ControllerProxyConfig
}
