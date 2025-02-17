package net.voxelpi.voxcloud.controller.api

import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.storage.property.MutablePropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.TagSet
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactService
import net.voxelpi.voxcloud.controller.api.instance.ControllerInstanceService

public interface CloudController : CloudNode {

    public val artifactService: ArtifactService

    public val instanceService: ControllerInstanceService

    public val properties: MutablePropertyMap

    public val tags: TagSet
}
