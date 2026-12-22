package net.voxelpi.voxcloud.controller.instance

import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.stream.JsonReader
import io.github.oshai.kotlinlogging.KotlinLogging
import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.util.gsonTypeTokenOf
import net.voxelpi.voxcloud.cloud.api.entity.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.entity.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactDescriptor
import net.voxelpi.voxcloud.controller.api.instance.InstanceDeploymentOptions
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxyTemplate
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerTemplate
import java.nio.file.Path
import kotlin.io.path.bufferedReader
import kotlin.io.path.div
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.nameWithoutExtension
import kotlin.io.path.notExists

class ControllerInstanceTemplateService(
    private val templatesDirectory: Path,
) {
    private val serverTemplatesDirectory: Path
        get() = templatesDirectory / "servers"

    private val logger = KotlinLogging.logger {}

    private var proxyTemplate: ControllerProxyTemplate? = null

    private val serverTemplates: MutableMap<String, ControllerServerTemplate> = mutableMapOf()

    fun load() {
        val gson = GsonBuilder().apply {
            setPrettyPrinting()
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        }.create()

        // Check that the proxy template config exists.
        val proxyTemplateConfig = templatesDirectory / "proxy.json"
        if (proxyTemplateConfig.notExists()) {
            logger.error { "Proxy template config doesn't exist." }
        }

        val proxyTemplateResult = parseProxyTemplate(gson, JsonParser.parseReader(JsonReader(proxyTemplateConfig.bufferedReader())))
        if (proxyTemplateResult.isSuccess) {
            this.proxyTemplate = proxyTemplateResult.getOrThrow()
            logger.info { "Loaded proxy template" }
        } else {
            logger.error(proxyTemplateResult.exceptionOrNull()) { "Failed to load proxy template" }
        }

        for (templateFile in serverTemplatesDirectory.listDirectoryEntries("*.json")) {
            try {
                if (!templateFile.isRegularFile()) {
                    continue
                }

                val serverTemplateResult = parseServerTemplate(gson, JsonParser.parseReader(JsonReader(templateFile.bufferedReader())))
                if (serverTemplateResult.isSuccess) {
                    val serverTemplate = serverTemplateResult.getOrThrow()
                    serverTemplates[serverTemplate.id] = serverTemplate
                } else {
                    logger.error(serverTemplateResult.exceptionOrNull()) { "Failed to load server template '${templateFile.nameWithoutExtension}'" }
                }
            } catch (exception: Exception) {
                logger.error(exception) { "Failed to load server template '${templateFile.name}'" }
            }
        }
        logger.info { "Loaded server templates (${serverTemplates.size}): ${serverTemplates.keys.joinToString(", ")}" }
    }

    private fun parseProxyTemplate(gson: Gson, json: JsonElement): Result<ControllerProxyTemplate> = runCatching {
        require(json is JsonObject) { "Proxy template must be a JsonObject." }

        val id = json["id"].asString
        val name = json["name"].asString
        val platform = json["platform"]?.asString?.let(InstancePlatform.Proxy::fromId)
            ?: throw IllegalStateException("Proxy template is missing a valid proxy platform definition.")

        val properties = MutablePropertyMapState.fromJson(json["properties"]?.asJsonObject ?: JsonObject())
        properties.removeEphemeralProperties()
        val tags = MutableTagSetState(json["tags"]?.asJsonArray?.map { Key.key(it.asString) }?.toMutableSet() ?: mutableSetOf())
        tags.removeEphemeralTags()

        val application = gson.fromJson(json["application"], ArtifactDescriptor::class.java)

        val addonsConfigName = if (json.has("plugins")) {
            "plugins"
        } else if (json.has("mods")) {
            "mods"
        } else {
            null
        }
        val addons = addonsConfigName?.let { addonsConfigName ->
            gson.fromJson(json[addonsConfigName], gsonTypeTokenOf<Map<String, String>>())
                .map { [artifact, tag] -> ArtifactDescriptor(artifact, tag) }
        } ?: emptyList()

        val includes = json["includes"].asJsonArray.map { it.asString }

        val deploymentOptions = gson.fromJson(json["deployment"], InstanceDeploymentOptions::class.java)

        return@runCatching ControllerProxyTemplate(id, name, platform, properties, tags, application, addons, includes, deploymentOptions)
    }

    private fun parseServerTemplate(gson: Gson, json: JsonElement): Result<ControllerServerTemplate> = runCatching {
        require(json is JsonObject) { "Server template must be a JsonObject." }

        val id = json["id"].asString
        val name = json["name"].asString
        val platform = json["platform"]?.asString?.let(InstancePlatform.Server::fromId)
            ?: throw IllegalStateException("Server template is missing a valid server platform definition.")

        val properties = MutablePropertyMapState.fromJson(json["properties"]?.asJsonObject ?: JsonObject())
        properties.removeEphemeralProperties()
        val tags = MutableTagSetState(json["tags"]?.asJsonArray?.map { Key.key(it.asString) }?.toMutableSet() ?: mutableSetOf())
        tags.removeEphemeralTags()

        val persistent = json["persistent"]?.asBoolean == true
        val startOnLoad = json["start_on_load"]?.asBoolean == true

        val application = gson.fromJson(json["application"], ArtifactDescriptor::class.java)

        val addonsConfigName = if (json.has("plugins")) {
            "plugins"
        } else if (json.has("mods")) {
            "mods"
        } else {
            null
        }
        val addons = addonsConfigName?.let { addonsConfigName ->
            gson.fromJson(json[addonsConfigName], gsonTypeTokenOf<Map<String, String>>())
                .map { [artifact, tag] -> ArtifactDescriptor(artifact, tag) }
        } ?: emptyList()

        val includes = json["includes"].asJsonArray.map { it.asString }

        val deploymentOptions = gson.fromJson(json["deployment"], InstanceDeploymentOptions::class.java)

        return@runCatching ControllerServerTemplate(
            id,
            name,
            platform,
            properties,
            tags,
            persistent,
            startOnLoad,
            application,
            addons,
            includes,
            deploymentOptions,
        )
    }

    fun proxyTemplate(): ControllerProxyTemplate? {
        return proxyTemplate
    }

    fun serverTemplate(id: String): ControllerServerTemplate? {
        return serverTemplates[id]
    }

    fun serverTemplates(): Collection<ControllerServerTemplate> {
        return serverTemplates.values
    }
}
