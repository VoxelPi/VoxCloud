package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant
import net.voxelpi.voxcloud.controller.instance.ControllerInstanceTemplate

data class ControllerProxyTemplate(
    override val id: String,
    override val name: String,
    override val platform: InstancePlatform.Proxy,
    override val application: ArtifactVariant<*>,
    override val addons: List<ArtifactVariant<*>>,
    override val includes: List<String>,
) : ControllerInstanceTemplate
