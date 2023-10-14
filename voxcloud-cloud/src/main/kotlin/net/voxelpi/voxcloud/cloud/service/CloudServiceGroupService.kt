package net.voxelpi.voxcloud.cloud.service

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.stream.JsonReader
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.api.service.NetworkServiceGroupService
import net.voxelpi.voxcloud.api.service.proxy.NetworkProxyGroup
import net.voxelpi.voxcloud.api.service.server.NetworkServerGroup
import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.service.proxy.CloudProxyGroup
import net.voxelpi.voxcloud.cloud.service.server.CloudServerGroup
import java.io.FileNotFoundException
import kotlin.io.path.bufferedReader
import kotlin.io.path.notExists

class CloudServiceGroupService(private val cloud: VoxCloud) : NetworkServiceGroupService {

    private val logger = KotlinLogging.logger {}

    private lateinit var proxyGroup: CloudProxyGroup

    private val serverGroups: MutableMap<String, CloudServerGroup> = mutableMapOf()

    fun load(): Result<Unit> {
        val gson = GsonBuilder().apply {
            setPrettyPrinting()
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        }.create()

        // Check that the proxy group config exists.
        val proxyGroupConfig = cloud.workspaceService.configDirectory.resolve("proxy.json")
        if (proxyGroupConfig.notExists()) {
            logger.error { "Proxy group config doesn't exist." }
            return Result.failure(FileNotFoundException("proxy.json"))
        }

        this.proxyGroup = gson.fromJson(JsonParser.parseReader(JsonReader(proxyGroupConfig.bufferedReader())), CloudProxyGroup::class.java)
        logger.info { "Successfully loaded proxy group config." }

        return Result.success(Unit)
    }

    override fun proxyGroup(): NetworkProxyGroup {
        TODO("Not yet implemented")
    }

    override fun serverGroup(id: String): NetworkServerGroup {
        TODO("Not yet implemented")
    }
}
