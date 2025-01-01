package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.GsonBuilder
import net.voxelpi.mclib.api.extension.registerSerializer

public fun GsonBuilder.registerVoxCloudNetworkTypeAdapters() {
    registerSerializer(NetworkIdSerializer)
}
