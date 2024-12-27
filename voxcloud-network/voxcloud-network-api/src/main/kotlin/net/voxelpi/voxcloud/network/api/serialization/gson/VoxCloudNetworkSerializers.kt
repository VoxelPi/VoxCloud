package net.voxelpi.voxcloud.network.api.serialization.gson

import com.google.gson.GsonBuilder
import net.voxelpi.mclib.api.extension.registerSerializer

fun GsonBuilder.registerVoxCloudNetworkTypeAdapters() {
    registerSerializer(NetworkIdSerializer)
}
