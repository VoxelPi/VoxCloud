package net.voxelpi.voxcloud.cloud.service

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.stream.JsonReader
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.VoxCloud
import net.voxelpi.voxcloud.cloud.util.PaperMCDownloadsAPI
import net.voxelpi.voxcloud.network.api.service.NetworkService
import java.nio.file.Path
import kotlin.io.path.bufferedReader
import kotlin.io.path.copyTo
import kotlin.io.path.createDirectories

abstract class CloudService(
    protected val cloud: VoxCloud,
    override val group: CloudServiceGroup,
) : NetworkService {

    private val logger = KotlinLogging.logger {}

    val directory: Path
        get() = cloud.workspaceService.tempDirectory.resolve(serviceId.toString())

    val process: CloudServiceProcess = CloudServiceProcess(this)

    var applicationPath: Path? = null
        private set

    private fun applicationTemplatePath(): Path {
        val gson = GsonBuilder().apply {
            setPrettyPrinting()
            setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        }.create()

        val softwarePath = cloud.workspaceService.applicationDirectory.resolve(group.software.project).resolve("${group.software.project}.jar")
        val build = gson.fromJson(
            JsonParser.parseReader(JsonReader(softwarePath.resolve("build.json").bufferedReader())),
            PaperMCDownloadsAPI.ProjectVersionBuildInformation::class.java
        )
        val download = build.downloads[group.software.download]!!
        return softwarePath.resolve(download.name)
    }

    fun prepare() {
        directory.createDirectories()

        val applicationTemplatePath = applicationTemplatePath()
        val applicationName = applicationTemplatePath.fileName
        applicationPath = directory.resolve(applicationName)
        applicationTemplatePath.copyTo(applicationPath!!, overwrite = true)
        logger.info { "Prepared service ${serviceId.name}" }
    }

    fun start() {
        process.start()
        logger.info { "Started service ${serviceId.name}" }
    }

    fun stop() {
        process.stop()
        logger.info { "Stopped service ${serviceId.name}" }
    }
}
