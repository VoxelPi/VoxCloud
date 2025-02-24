package net.voxelpi.voxcloud.server.player

import net.voxelpi.voxcloud.cloud.player.CloudPlayerImpl
import net.voxelpi.voxcloud.server.api.player.ServerPlayer

interface ServerPlayerImpl : CloudPlayerImpl, ServerPlayer
