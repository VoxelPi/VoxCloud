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
import net.voxelpi.voxcloud.network.api.service.server.NetworkServerGroup
import java.io.FileNotFoundException
import kotlin.io.path.bufferedReader
import kotlin.io.path.notExists

class CloudServiceTemplateService(private val cloud: VoxCloud) : NetworkServiceGroupService {

    private val logger = KotlinLogging.logger {}

    private lateinit var proxyGroup: CloudProxyTemplate

    private val serverGroups: MutableMap<String, CloudServerTemplate> = mutableMapOf()

    fun load(): Result<Unit> {
        val gson = GsonBuilder().apply {
            setPrettyPrinting()
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        }.create()

        // Check that the proxy group config exists.
        val proxyGroupConfig = cloud.workspaceService.configDirectory.resolve("proxy.json")
        if (proxyGroupConfig.notExists()) {
            logger.error { "Proxy template config doesn't exist." }
            return Result.failure(FileNotFoundException("proxy.json"))
        }

        this.proxyGroup = gson.fromJson(JsonParser.parseReader(JsonReader(proxyGroupConfig.bufferedReader())), CloudProxyTemplate::class.java)
        logger.info { "Successfully loaded proxy group config." }

        return Result.success(Unit)
    }

    override fun proxyTemplate(): CloudProxyTemplate {
        return proxyGroup
    }

    override fun serverGroup(id: String): NetworkServerGroup {
        TODO("Not yet implemented")
    }
}
