package net.voxelpi.voxcloud.controller.api.instance.server

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.state.PropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.TagSetState
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDescriptor
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceTemplate

@JvmRecord
public data class ControllerServerTemplate(
    override val id: String,
    override val name: String,
    override val platform: InstancePlatform.Server,
    override val properties: PropertyMapState,
    override val tags: TagSetState,
    public val persistent: Boolean,
    public val startOnLoad: Boolean,
    override val application: ArtifactDescriptor,
    override val addons: List<ArtifactDescriptor>,
    override val includes: List<String>,
) : ControllerInstanceTemplate {

    public fun createConfig(id: CloudId): ControllerServerConfig.Template {
        return ControllerServerConfig.Template(id, this, persistent)
    }
}
