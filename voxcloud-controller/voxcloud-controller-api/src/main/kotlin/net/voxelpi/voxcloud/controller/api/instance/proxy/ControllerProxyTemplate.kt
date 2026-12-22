package net.voxelpi.voxcloud.controller.api.instance.proxy

import net.voxelpi.voxcloud.cloud.api.entity.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.TagSetState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDescriptor
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceTemplate
import net.voxelpi.voxcloud.controller.api.instance.InstanceDeploymentOptions

@JvmRecord
public data class ControllerProxyTemplate(
    override val id: String,
    override val name: String,
    override val platform: InstancePlatform.Proxy,
    override val properties: PropertyMapState,
    override val tags: TagSetState,
    override val application: ArtifactDescriptor,
    override val addons: List<ArtifactDescriptor>,
    override val includes: List<String>,
    override val deploymentOptions: InstanceDeploymentOptions,
) : ControllerInstanceTemplate
