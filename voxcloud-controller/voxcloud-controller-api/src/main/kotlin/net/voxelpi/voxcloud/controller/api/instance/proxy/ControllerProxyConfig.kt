package net.voxelpi.voxcloud.controller.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.TagSetState
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceConfig
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceTemplate

public interface ControllerProxyConfig : ControllerInstanceConfig {

    override val platform: InstancePlatform.Proxy
        get() = application.artifact.platform as InstancePlatform.Proxy

    @JvmRecord
    public data class Template(
        override val id: CloudId,
        override val template: ControllerInstanceTemplate,
    ) : ControllerInstanceConfig.Template, ControllerProxyConfig {

        override val properties: PropertyMapState
            get() = template.properties

        override val tags: TagSetState
            get() = template.tags
    }

    @JvmRecord
    public data class Standalone(
        override val id: CloudId,
        override val properties: PropertyMapState,
        override val tags: TagSetState,
        override val platform: InstancePlatform.Proxy,
        override val application: ArtifactVariant<*>,
        override val addons: List<ArtifactVariant<*>>,
        override val includes: List<String>,
    ) : ControllerInstanceConfig.Standalone, ControllerProxyConfig
}
