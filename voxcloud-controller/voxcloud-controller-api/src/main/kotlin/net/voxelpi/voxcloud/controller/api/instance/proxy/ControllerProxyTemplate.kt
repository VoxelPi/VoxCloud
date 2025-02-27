package net.voxelpi.voxcloud.controller.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.TagSetState
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceTemplate

@JvmRecord
public data class ControllerProxyTemplate(
    override val id: String,
    override val name: String,
    override val properties: PropertyMapState,
    override val tags: TagSetState,
    override val platform: InstancePlatform.Proxy,
    override val application: ArtifactVariant<*>,
    override val addons: List<ArtifactVariant<*>>,
    override val includes: List<String>,
) : ControllerInstanceTemplate
