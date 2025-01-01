package net.voxelpi.voxcloud.controller.instance.server

import net.voxelpi.voxcloud.controller.instance.ControllerInstanceTemplate

data class ControllerServerTemplate(
    override val id: String,
    override val name: String,
    override val includes: List<String>,
) : ControllerInstanceTemplate
