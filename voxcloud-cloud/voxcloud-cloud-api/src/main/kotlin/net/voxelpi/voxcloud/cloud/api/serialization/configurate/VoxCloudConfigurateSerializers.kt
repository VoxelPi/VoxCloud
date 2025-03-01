package net.voxelpi.voxcloud.cloud.api.serialization.configurate

import net.voxelpi.mclib.api.extension.register
import net.voxelpi.mclib.api.serialization.configurate.MCLibConfigurateSerializers
import org.spongepowered.configurate.serialize.TypeSerializerCollection

public object VoxCloudConfigurateSerializers {

    public val serializers: TypeSerializerCollection = TypeSerializerCollection.defaults().childBuilder().apply {
        // Register MCLib serializers
        registerAll(MCLibConfigurateSerializers.serializers)

        // Register custom type adapters.
        register(ResourcePackSourceTypeSerializer)
    }.build()
}
