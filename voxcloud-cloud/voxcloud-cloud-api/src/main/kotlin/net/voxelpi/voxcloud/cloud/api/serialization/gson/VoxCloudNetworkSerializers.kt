package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.GsonBuilder
import net.voxelpi.mclib.api.serialization.gson.mcLibSerializers
import net.voxelpi.voxcloud.cloud.api.CloudId

public fun GsonBuilder.registerVoxCloudTypeAdapters() {
    mcLibSerializers()
    this.registerTypeHierarchyAdapter(CloudId::class.java, CloudIdSerializer)
}
