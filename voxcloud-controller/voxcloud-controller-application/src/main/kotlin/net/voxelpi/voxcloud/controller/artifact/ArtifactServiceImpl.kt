package net.voxelpi.voxcloud.controller.artifact

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import io.github.oshai.kotlinlogging.KotlinLogging
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlatform
import net.voxelpi.voxcloud.controller.CloudControllerImpl
import net.voxelpi.voxcloud.controller.api.artifact.Artifact
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactConfig
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactService
import net.voxelpi.voxcloud.controller.api.artifact.ArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.external.ExternalArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.fabricmc.FabricMCArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.local.LocalArtifactSource
import net.voxelpi.voxcloud.controller.artifact.source.papermc.PaperMCArtifactSource
import kotlin.io.path.bufferedReader
import kotlin.io.path.listDirectoryEntries
import kotlin.reflect.jvm.javaType
import kotlin.reflect.typeOf

class ArtifactServiceImpl(
    private val controller: CloudControllerImpl,
) : ArtifactService {

    private val configurationDirectory = controller.workspace.artifactConfigDirectory
    private val dataDirectory = controller.workspace.artifactsDataDirectory

    private val artifacts: MutableMap<String, Artifact<*>> = mutableMapOf()

    private val artifactSources: MutableMap<String, ArtifactSource<*>> = mutableMapOf()

    private val gson = GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create()

    init {
        // Register artifact sources.
        registerArtifactSource(ExternalArtifactSource(dataDirectory))
        registerArtifactSource(LocalArtifactSource(dataDirectory))
        registerArtifactSource(PaperMCArtifactSource(dataDirectory))
        registerArtifactSource(FabricMCArtifactSource(dataDirectory))
    }

    @Suppress("UNCHECKED_CAST")
    fun load() {
        for (artifactConfigFile in configurationDirectory.listDirectoryEntries("*.json")) {
            val serializedArtifactConfig = JsonParser.parseReader(artifactConfigFile.bufferedReader()).asJsonObject

            // Get the id of the artifact.
            val id = serializedArtifactConfig["id"].asString

            // Get the platform of the artifact.
            val platform = InstancePlatform.fromId(serializedArtifactConfig["platform"].asString)
            if (platform == null) {
                logger.warn { "Unable to load artifact $id. Invalid platform '${serializedArtifactConfig["platform"].asString}'" }
                continue
            }

            // Get the source of the artifact.
            val source = artifactSource(serializedArtifactConfig["source"].asString)
            if (source == null) {
                logger.warn { "Unable to load artifact $id. Invalid source '${serializedArtifactConfig["source"].asString}'" }
                continue
            }

            // Get the config of the artifact.
            val config = gson.fromJson<ArtifactConfig>(serializedArtifactConfig["config"], source.configClass.java)

            val versionTags = gson.fromJson<MutableMap<String, String>>(serializedArtifactConfig["version_tags"], typeOf<MutableMap<String, String>>().javaType)

            // Create and register the artifact.
            val artifact = Artifact(id, platform, source as ArtifactSource<ArtifactConfig>, config, versionTags)
            artifacts[id] = artifact
        }

        logger.info { "Loaded ${artifacts.size} artifacts: [${artifacts.keys.joinToString(", ")}]" }
    }

    override fun artifactSource(id: String): ArtifactSource<*>? {
        return artifactSources[id]
    }

    override fun artifactSources(): Collection<ArtifactSource<*>> {
        return artifactSources.values
    }

    override fun artifact(id: String): Artifact<*>? {
        return artifacts[id]
    }

    override fun artifacts(): Collection<Artifact<*>> {
        return artifacts.values
    }

    private fun registerArtifactSource(source: ArtifactSource<*>) {
        artifactSources[source.id] = source
    }

    companion object {
        private val logger = KotlinLogging.logger {}
    }
}
