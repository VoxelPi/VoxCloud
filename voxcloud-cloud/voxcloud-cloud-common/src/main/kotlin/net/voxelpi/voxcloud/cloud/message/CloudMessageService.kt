package net.voxelpi.voxcloud.cloud.message

import net.kyori.adventure.text.Component
import net.kyori.moonshine.annotation.Message

interface CloudMessageService {

    @Message("prefix")
    fun prefix(): Component
}
