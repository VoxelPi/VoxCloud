package net.voxelpi.voxcloud.controller.instance

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.stream.JsonReader
import io.github.oshai.kotlinlogging.KotlinLogging
import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.cloud.api.storage.property.state.MutablePropertyMapState
import net.voxelpi.voxcloud.cloud.api.storage.tag.state.MutableTagSetState
import net.voxelpi.voxcloud.controller.ControllerImpl
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactVariant
import net.voxelpi.voxcloud.controller.api.instance.proxy.ControllerProxyTemplate
import net.voxelpi.voxcloud.controller.api.instance.server.ControllerServerTemplate
import kotlin.io.path.bufferedReader
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.nameWithoutExtension
import kotlin.io.path.notExists

class ControllerInstanceTemplateService(private val controller: ControllerImpl) {

    private val logger = KotlinLogging.logger {}

    private var proxyTemplate: ControllerProxyTemplate? = null

    private val serverTemplates: MutableMap<String, ControllerServerTemplate> = mutableMapOf()

    fun load() {
        val gson = GsonBuilder().apply {
            setPrettyPrinting()
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        }.create()

        // Check that the proxy template config exists.
        val proxyTemplateConfig = controller.workspace.configDirectory.resolve("proxy.json")
        if (proxyTemplateConfig.notExists()) {
            logger.error { "Proxy template config doesn't exist." }
        }

        val proxyTemplateResult = parseProxyTemplate(JsonParser.parseReader(JsonReader(proxyTemplateConfig.bufferedReader())))
        if (proxyTemplateResult.isSuccess) {
            this.proxyTemplate = proxyTemplateResult.getOrThrow()
            logger.info { "Loaded proxy template" }
        } else {
            logger.error(proxyTemplateResult.exceptionOrNull()) { "Failed to load proxy template" }
        }

        for (templateFile in controller.workspace.serverTemplatesDirectory.listDirectoryEntries("*.json")) {
            try {
                if (!templateFile.isRegularFile()) {
                    continue
                }

                val serverTemplateResult = parseServerTemplate(JsonParser.parseReader(JsonReader(templateFile.bufferedReader())))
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
        logger.info { "Loaded ${serverTemplates.size} server templates: [${serverTemplates.keys.joinToString(", ")}]" }
    }

    private fun parseProxyTemplate(json: JsonElement): Result<ControllerProxyTemplate> = runCatching {
        require(json is JsonObject) { "Proxy template must be a JsonObject." }

        val id = json["id"].asString
        val name = json["name"].asString
        val properties = MutablePropertyMapState.fromJson(json["properties"]?.asJsonObject ?: JsonObject())
        properties.removeEphemeralProperties()
        val tags = MutableTagSetState(json["tags"]?.asJsonArray?.map { Key.key(it.asString) }?.toMutableSet() ?: mutableSetOf())
        tags.removeEphemeralTags()

        val applicationConfig = json["application"].asJsonObject
        val applicationId = applicationConfig["id"].asString
        val applicationVersion = applicationConfig["version"].asString
        val application = controller.artifactService.artifact(applicationId) ?: run {
            throw IllegalArgumentException("Unknown artifact '$applicationId'")
        }
        val applicationVariant = application.variant(applicationVersion) ?: run {
            throw IllegalArgumentException("Artifact '$applicationId' version '$applicationVersion' is not installed")
        }

        val addonsConfigName = if (json.has("plugins")) {
            "plugins"
        } else if (json.has("mods")) {
            "mods"
        } else {
            null
        }
        val addons = if (addonsConfigName != null) {
            val addonConfigs = json[addonsConfigName].asJsonArray
            addonConfigs.mapNotNull { addonConfig ->
                if (addonConfig !is JsonObject) {
                    return@mapNotNull null
                }
                val artifact = controller.artifactService.artifact(addonConfig["id"].asString) ?: return@mapNotNull null
                artifact.variant(addonConfig["version"].asString)
            }
        } else {
            emptyList<ArtifactVariant<*>>()
        }

        val includes = json["includes"].asJsonArray.map { it.asString }

        val platform = application.platform as? InstancePlatform.Proxy ?: run {
            throw IllegalArgumentException("Artifact is for a server platform, but a proxy platform is required")
        }

        return@runCatching ControllerProxyTemplate(id, name, properties, tags, platform, applicationVariant, addons, includes)
    }

    private fun parseServerTemplate(json: JsonElement): Result<ControllerServerTemplate> = runCatching {
        require(json is JsonObject) { "Server template must be a JsonObject." }

        val id = json["id"].asString
        val name = json["name"].asString
        val properties = MutablePropertyMapState.fromJson(json["properties"]?.asJsonObject ?: JsonObject())
        properties.removeEphemeralProperties()
        val tags = MutableTagSetState(json["tags"]?.asJsonArray?.map { Key.key(it.asString) }?.toMutableSet() ?: mutableSetOf())
        tags.removeEphemeralTags()
        val persistent = json["persistent"]?.asBoolean == true
        val startOnLoad = json["start_on_load"]?.asBoolean == true

        val applicationConfig = json["application"].asJsonObject
        val applicationId = applicationConfig["id"].asString
        val applicationVersion = applicationConfig["version"].asString
        val application = controller.artifactService.artifact(applicationId) ?: run {
            throw IllegalArgumentException("Unknown artifact '$applicationId'")
        }
        val applicationVariant = application.variant(applicationVersion) ?: run {
            throw IllegalArgumentException("artifact artifact '$applicationId' version '$applicationVersion'")
        }

        val addonsConfigName = if (json.has("plugins")) {
            "plugins"
        } else if (json.has("mods")) {
            "mods"
        } else {
            null
        }
        val addons = if (addonsConfigName != null) {
            val addonConfigs = json[addonsConfigName].asJsonArray
            addonConfigs.mapNotNull { addonConfig ->
                if (addonConfig !is JsonObject) {
                    return@mapNotNull null
                }
                val artifact = controller.artifactService.artifact(addonConfig["id"].asString) ?: return@mapNotNull null
                artifact.variant(addonConfig["version"].asString)
            }
        } else {
            emptyList<ArtifactVariant<*>>()
        }

        val includes = json["includes"].asJsonArray.map { it.asString }

        val platform = application.platform as? InstancePlatform.Server ?: run {
            throw IllegalArgumentException("Artifact is for a proxy platform, but a server platform is required")
        }

        return@runCatching ControllerServerTemplate(
            id,
            name,
            properties,
            tags,
            persistent,
            startOnLoad,
            platform,
            applicationVariant,
            addons,
            includes,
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
