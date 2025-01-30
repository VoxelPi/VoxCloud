package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.GsonBuilder
import net.voxelpi.voxcloud.cloud.api.CloudId

public fun GsonBuilder.registerVoxCloudNetworkTypeAdapters() {
    this.registerTypeHierarchyAdapter(CloudId::class.java, CloudIdSerializer)
}
