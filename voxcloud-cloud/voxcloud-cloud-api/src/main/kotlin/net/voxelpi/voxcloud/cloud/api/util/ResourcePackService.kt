package net.voxelpi.voxcloud.cloud.api.util

import com.google.gson.JsonParser
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import org.spongepowered.configurate.objectmapping.ConfigSerializable

public object ResourcePackService {

    public sealed interface ResourcePackSource {

        @ConfigSerializable
        @JvmRecord
        public data class Static(
            val url: String,
            val sha1: String,
        ) : ResourcePackSource

        public data class Request(
            val serviceUrl: String,
            val projectId: String,
        ) : ResourcePackSource
    }

    public suspend fun resolveResourcePackSource(source: ResourcePackSource?): Result<ResourcePackSource.Static?> {
        if (source == null) {
            return Result.success(null)
        }

        return runCatching {
            when (source) {
                is ResourcePackSource.Request -> {
                    val client = HttpClient()
                    val response = client.get("${source.serviceUrl}/projects/${source.projectId}")
                    if (!response.status.isSuccess()) {
                        throw IllegalStateException("Unable to fetch resource pack, received response ${response.status.value} ${response.status.description}")
                    }

                    val responseText = response.bodyAsText()
                    val responseData = JsonParser.parseString(responseText).asJsonObject

                    val sha1 = responseData.getAsJsonPrimitive("sha1").asString
                    val url = "${source.serviceUrl}/projects/${source.projectId}/packs/$sha1"

                    ResourcePackSource.Static(url, sha1)
                }
                is ResourcePackSource.Static -> {
                    source
                }
            }
        }
    }
}
