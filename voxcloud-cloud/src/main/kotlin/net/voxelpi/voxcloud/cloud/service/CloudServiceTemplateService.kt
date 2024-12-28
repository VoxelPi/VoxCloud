package net.voxelpi.voxcloud.cloud.service

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.stream.JsonReader
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.service.proxy.CloudProxyTemplate
import net.voxelpi.voxcloud.cloud.service.server.CloudServerTemplate
import net.voxelpi.voxcloud.network.api.service.NetworkServiceGroupService
import java.io.FileNotFoundException
import kotlin.io.path.bufferedReader
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.notExists

class CloudServiceTemplateService(private val cloud: VoxCloud) : NetworkServiceGroupService {

    private val logger = KotlinLogging.logger {}

    private lateinit var proxyTemplate: CloudProxyTemplate

    private val serverTemplates: MutableMap<String, CloudServerTemplate> = mutableMapOf()

    fun load(): Result<Unit> {
        val gson = GsonBuilder().apply {
            setPrettyPrinting()
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        }.create()

        // Check that the proxy template config exists.
        val proxyTemplateConfig = cloud.workspaceService.configDirectory.resolve("proxy.json")
        if (proxyTemplateConfig.notExists()) {
            logger.error { "Proxy template config doesn't exist." }
            return Result.failure(FileNotFoundException("proxy.json"))
        }

        this.proxyTemplate = gson.fromJson(JsonParser.parseReader(JsonReader(proxyTemplateConfig.bufferedReader())), CloudProxyTemplate::class.java)
        logger.info { "Loaded proxy template" }

        for (templateFile in cloud.workspaceService.templatesDirectory.listDirectoryEntries("*.json")) {
            if (!templateFile.isRegularFile()) {
                continue
            }

            val templateConfig = gson.fromJson(JsonParser.parseReader(JsonReader(templateFile.bufferedReader())), CloudServerTemplate::class.java)
            serverTemplates[templateConfig.id] = templateConfig
            logger.info { "Loaded server template '${templateConfig.id}'" }
        }

        return Result.success(Unit)
    }

    override fun proxyTemplate(): CloudProxyTemplate {
        return proxyTemplate
    }

    override fun serverTemplate(id: String): CloudServerTemplate? {
        return serverTemplates[id]
    }
}
