package net.voxelpi.voxcloud.cloud.api.serialization.gson

import com.google.gson.GsonBuilder
import net.voxelpi.mclib.api.extension.registerTypeAdapter
import net.voxelpi.mclib.api.extension.registerTypeHierarchyAdapter
import net.voxelpi.mclib.api.serialization.gson.mcLibSerializers
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSession
import net.voxelpi.voxcloud.cloud.api.util.ResourcePackService

public fun GsonBuilder.registerVoxCloudTypeAdapters() {
    mcLibSerializers()
    registerTypeHierarchyAdapter<CloudId>(CloudIdSerializer)
    registerTypeAdapter<CloudUserSession.Active>(ActiveCloudUserSessionSerializer)
    registerTypeHierarchyAdapter<ResourcePackService.ResourcePackSource>(ResourcePackSourceSerializer)
}
