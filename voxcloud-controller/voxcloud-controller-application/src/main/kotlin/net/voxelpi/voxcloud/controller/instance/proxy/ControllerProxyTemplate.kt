package net.voxelpi.voxcloud.controller.instance.proxy

import net.voxelpi.voxcloud.controller.instance.ControllerInstanceTemplate

data class ControllerProxyTemplate(
    override val id: String,
    override val name: String,
    override val includes: List<String>,
) : ControllerInstanceTemplate
