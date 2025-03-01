package net.voxelpi.voxcloud.cloud.api.serialization.configurate

import net.voxelpi.voxcloud.cloud.api.util.ResourcePackService
import org.spongepowered.configurate.ConfigurationNode
import org.spongepowered.configurate.serialize.TypeSerializer
import java.lang.reflect.Type

public object ResourcePackSourceTypeSerializer : TypeSerializer<ResourcePackService.ResourcePackSource> {

    override fun serialize(type: Type, source: ResourcePackService.ResourcePackSource?, node: ConfigurationNode) {
        if (source == null) {
            return
        }

        when (source) {
            is ResourcePackService.ResourcePackSource.Request -> {
                node.node("type", "request")
                node.node("service_url", source.serviceUrl)
                node.node("project_id", source.projectId)
            }
            is ResourcePackService.ResourcePackSource.Static -> {
                node.node("type", "static")
                node.node("url", source.url)
                node.node("sha1", source.sha1)
            }
        }
    }

    override fun deserialize(type: Type, node: ConfigurationNode): ResourcePackService.ResourcePackSource {
        return when (val typeId = node.node("type").getString("static")) {
            "static" -> {
                val url = node.node("url").string!!
                val sha1 = node.node("sh1").string!!
                ResourcePackService.ResourcePackSource.Static(url, sha1)
            }
            "request" -> {
                val serviceUrl = node.node("service_url").string!!
                val projectId = node.node("project_id").string!!
                ResourcePackService.ResourcePackSource.Request(serviceUrl, projectId)
            }
            else -> {
                throw IllegalArgumentException("Invalid resource pack source type $typeId")
            }
        }
    }
}
