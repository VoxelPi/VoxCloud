package net.voxelpi.voxcloud.proxy.velocity.player

import com.velocitypowered.api.event.Continuation
import com.velocitypowered.api.event.PostOrder
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.connection.DisconnectEvent
import com.velocitypowered.api.event.connection.LoginEvent
import com.velocitypowered.api.event.connection.PostLoginEvent
import com.velocitypowered.api.event.player.KickedFromServerEvent
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent
import com.velocitypowered.api.event.player.PlayerResourcePackStatusEvent
import com.velocitypowered.api.event.player.ServerPostConnectEvent
import com.velocitypowered.api.event.player.configuration.PlayerConfigurationEvent
import com.velocitypowered.api.proxy.Player
import com.velocitypowered.api.proxy.ProxyServer
import io.lettuce.core.api.coroutines
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.kyori.adventure.key.Key
import net.kyori.adventure.resource.ResourcePackInfo
import net.kyori.adventure.resource.ResourcePackRequest
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage.miniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.mclib.proxy.velocity.api.util.minecraftProfile
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.cache.CloudCache
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import net.voxelpi.voxcloud.cloud.api.instance.proxy.ProxyProperties
import net.voxelpi.voxcloud.cloud.api.instance.server.ServerTags
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.cloud.api.user.data.CloudUserData
import net.voxelpi.voxcloud.cloud.api.user.data.MutableCloudUserData
import net.voxelpi.voxcloud.cloud.api.user.session.CloudUserSession
import net.voxelpi.voxcloud.cloud.api.util.ResourcePackService
import net.voxelpi.voxcloud.cloud.cache.VoxCloudCacheKeys
import net.voxelpi.voxcloud.cloud.config.ProxyConfig
import net.voxelpi.voxcloud.cloud.user.data.CloudUserDataStorage
import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import net.voxelpi.voxcloud.proxy.player.ProxyCloudPlayerServiceImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherPlugin
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityCloudPlayerService
import net.voxelpi.voxcloud.proxy.velocity.server.VelocityServerAdapterImpl
import java.net.URI
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.jvm.optionals.getOrDefault
import kotlin.jvm.optionals.getOrElse

class VelocityCloudPlayerServiceImpl(
    private val tether: VelocityProxyTetherImpl,
    private val proxy: ProxyServer,
    private val plugin: VelocityProxyTetherPlugin,
    cloudCache: CloudCache,
    cloudLink: ProxyCloudLink,
    private val userDataStorage: CloudUserDataStorage,
) : ProxyCloudPlayerServiceImpl(cloudCache, cloudLink), VelocityCloudPlayerService {

    private val players: MutableMap<UUID, VelocityCloudPlayerImpl> = mutableMapOf()

    var resourcePackSource: ResourcePackService.ResourcePackSource? = null

    var tabList: ProxyConfig.TabList = ProxyConfig.TabList(emptyList(), emptyList())
        set(value) {
            field = value
            refreshTabListHeaderAndFooter()
        }

    init {
        proxy.eventManager.register(plugin, this)
    }

    override fun isOnline(uniqueId: UUID): Boolean {
        return proxy.getPlayer(uniqueId).isPresent
    }

    override fun isOnline(username: String): Boolean {
        return proxy.getPlayer(username).isPresent
    }

    override fun player(uniqueId: UUID): VelocityCloudPlayerImpl? {
        return players[uniqueId]
    }

    override fun player(username: String): VelocityCloudPlayerImpl? {
        val velocityPlayer = proxy.getPlayer(username).getOrElse { return null }
        return players[velocityPlayer.uniqueId]
    }

    override fun player(velocityPlayer: Player): VelocityCloudPlayerImpl {
        return players[velocityPlayer.uniqueId]!!
    }

    override fun players(): Collection<VelocityCloudPlayerImpl> {
        return players.values
    }

    @Subscribe
    fun handle(event: LoginEvent, continuation: Continuation) {
        proxy.scheduler.buildTask(plugin) { _ ->
            runBlocking {
                try {
                    // Load user data.
                    val uniqueId = event.player.uniqueId
                    val profile = event.player.gameProfile.minecraftProfile()
                    val profileSnapshot = MinecraftProfileSnapshot(profile, Instant.now())
                    val userData = userDataStorage.load(uniqueId) ?: CloudUserData.createNewUser(profileSnapshot)

                    // Create session.
                    val session = CloudUserSession.Active.create(event.player.remoteAddress.address)

                    // Load properties.
                    val propertiesData = userData.properties.mutableCopy()
                    propertiesData[PlayerProperties.MINECRAFT_PROFILE] = profile
                    propertiesData[PlayerProperties.PROXY] = tether.id
                    propertiesData[PlayerProperties.SESSION] = session
                    propertiesData[PlayerProperties.PREVIOUS_PLAY_TIME] = tether.cloudUserSessionService.recordedPlayTime(uniqueId).seconds
                    propertiesData[PlayerProperties.FIRST_ONLINE] = (tether.cloudUserSessionService.firstRecordedOnline(uniqueId) ?: Instant.now()).epochSecond
                    val properties = MonitoredPropertyMap.create(
                        tether.cloudCache,
                        VoxCloudCacheKeys.playerProperties(event.player.uniqueId),
                        propertiesData,
                        false,
                    )

                    // Load tags.
                    val tagsData = userData.tags.mutableCopy()
                    tagsData.add(Key.key("voxcloud", "test"))
                    val tags = MonitoredTagSet.create(
                        tagsData,
                        tether.cloudCache,
                        "player",
                        CloudId.Simple(event.player.uniqueId, event.player.username),
                        unwatchOnDelete = false,
                    )

                    // Create player data.
                    val player = VelocityCloudPlayerImpl(tether, event.player, properties, tags, tether.cloudLink, session)
                    players[player.uniqueId] = player

                    // Save player profile.
                    plugin.tether.minecraftProfileProvider.saveProfileSnapshot(profileSnapshot)

                    // Register minecraft identity.
                    registerPlayerIdentityOnCloud(profile.minecraftIdentity)
                    cloudCache.connection.coroutines().set(VoxCloudCacheKeys.playerName(uniqueId), player.username)

                    continuation.resume()
                } catch (exception: Exception) {
                    tether.logger.error("Unable to create player cache data", exception)
                    continuation.resumeWithException(exception)
                }
            }
        }.schedule()

        // Update instance data.
        proxy.scheduler.buildTask(plugin) { _ ->
            runBlocking {
                tether.instance.properties.modify {
                    this[ProxyProperties.PLAYERS] = proxy.allPlayers.map { InstancePlayerInfo(it.uniqueId, it.username) }
                    this[ProxyProperties.PLAYER_COUNT] = proxy.playerCount
                }
            }
        }.delay(Duration.ofMillis(50)).schedule()
    }

    @Subscribe
    fun handle(event: DisconnectEvent) {
        configuredPlayers.remove(event.player.uniqueId)
        val player = players.remove(event.player.uniqueId) ?: return

        // Save user data.
        val userData = MutableCloudUserData(
            MinecraftProfileSnapshot(player.platformPlayer.gameProfile.minecraftProfile(), Instant.now()),
            player.properties.persistentState(),
            player.tags.persistentState(),
        )
        try {
            runBlocking {
                launch(Dispatchers.IO) { tether.cloudUserSessionService.storeActiveSession(player.uniqueId, player.session) }
                launch(Dispatchers.IO) { tether.cloudUserDataStorage.save(userData) }
            }
        } catch (exception: Exception) {
            plugin.logger.error("Failed to save player data of player ${event.player}", exception)
        }

        player.cleanup()
        tether.cloudCache.connection.sync().del(
            VoxCloudCacheKeys.playerName(event.player.uniqueId),
            VoxCloudCacheKeys.playerProperties(event.player.uniqueId),
            VoxCloudCacheKeys.playerTags(event.player.uniqueId),
        )

        if (!proxy.isShuttingDown) {
            runBlocking {
                val remainingPlayers = proxy.allPlayers
                    .filter { it.uniqueId != event.player.uniqueId }
                    .map { InstancePlayerInfo(it.uniqueId, it.username) }
                tether.instance.properties.modify {
                    this[ProxyProperties.PLAYERS] = remainingPlayers
                    this[ProxyProperties.PLAYER_COUNT] = remainingPlayers.size
                }

                // Set tab list decorations for all players.
                refreshTabListHeaderAndFooter()

                // Unregister minecraft identity.
                unregisterPlayerIdentityOnCloud(event.player.uniqueId, event.player.username)
            }
        }
    }

    @Subscribe
    fun handle(event: PostLoginEvent) {
        // Set tab list decorations for all players.
        refreshTabListHeaderAndFooter()
    }

    @Subscribe(order = PostOrder.FIRST)
    fun handle(event: ServerPostConnectEvent) {
        val player = tether.cloudPlayerService.player(event.player)
        val server = tether.serverAdapterService.adapter(event.player.currentServer.get().server).server
        runBlocking {
            player.properties[PlayerProperties.SERVER] = server.id
        }

        // Set tab list decorations.
        event.player.sendPlayerListHeaderAndFooter(generateTabListHeader(player, tabList.header), generateTabListFooter(player, tabList.footer))
    }

    @Subscribe
    fun handle(event: PlayerChooseInitialServerEvent) {
        val lobby = (tether.instanceService.findAnyServer(INITIAL_SERVER_TAGS)?.adapter as VelocityServerAdapterImpl?)?.platformServer
        event.setInitialServer(lobby)
    }

    private val configuredPlayers: MutableSet<UUID> = mutableSetOf()
    private val configContinuations: MutableMap<UUID, Continuation> = mutableMapOf()

    @Subscribe
    fun handle(event: PlayerConfigurationEvent, continuation: Continuation) {
        if (configuredPlayers.contains(event.player.uniqueId)) {
            continuation.resume()
            return
        }

        configContinuations[event.player.uniqueId] = continuation
        configuredPlayers.add(event.player.uniqueId)

        // Resolve resource pack.
        val unresolvedSource = resourcePackSource
        if (resourcePackSource == null) {
            continuation.resume()
            return
        }
        val resolvedSource = runBlocking { ResourcePackService.resolveResourcePackSource(unresolvedSource) }.getOrElse {
            tether.logger.error("Unable to resolve resource pack source, ${it.message}")
            continuation.resume()
            return
        }
        if (resolvedSource == null) {
            continuation.resume()
            return
        }

        // Create resource pack info.
        val resourcePack = ResourcePackInfo.resourcePackInfo().apply {
            uri(URI.create(resolvedSource.url))
            hash(resolvedSource.sha1)
        }

        // Create resource pack request.
        val request = ResourcePackRequest.resourcePackRequest().apply {
            packs(resourcePack)
            prompt(tether.messageService.resourcePackPrompt())
            required(true)
            build()
        }

        // Send resource pack request.
        event.player.sendResourcePacks(request)
    }

    @Subscribe
    fun handle(event: PlayerResourcePackStatusEvent) {
        val continuation = configContinuations.remove(event.player.uniqueId) ?: return
        continuation.resume()
    }

    @Subscribe
    fun handle(event: KickedFromServerEvent) {
        val lobbyServer = tether.instanceService.findAllServers(INITIAL_SERVER_TAGS).filterNot { it.name == event.server.serverInfo.name }.randomOrNull()
        if (lobbyServer == null) {
            event.result = KickedFromServerEvent.DisconnectPlayer.create(event.serverKickReason.getOrDefault(Component.empty()))
            return
        }

        val lobby = (lobbyServer.adapter as VelocityServerAdapterImpl).platformServer
        event.result = KickedFromServerEvent.RedirectPlayer.create(lobby, tether.messageService.playerSendToServer(lobby.serverInfo.name))
    }

    private fun generateTabListHeader(player: VelocityCloudPlayerImpl, base: Collection<String>): Component {
        return miniMessage().deserialize(
            base.joinToString("\n"),
            Placeholder.parsed("server", player.server?.name ?: "---"),
            Placeholder.parsed("players", proxy.playerCount.toString()),
        )
    }

    private fun generateTabListFooter(player: VelocityCloudPlayerImpl, base: Collection<String>): Component {
        return miniMessage().deserialize(
            base.joinToString("\n"),
            Placeholder.parsed("server", player.server?.name ?: "---"),
            Placeholder.parsed("players", proxy.playerCount.toString()),
        )
    }

    private fun refreshTabListHeaderAndFooter() {
        for (player in players()) {
            proxy.sendPlayerListHeaderAndFooter(generateTabListHeader(player, tabList.header), generateTabListFooter(player, tabList.footer))
        }
    }

    companion object {
        val INITIAL_SERVER_TAGS = setOf(ServerTags.OPEN, ServerTags.LOBBY)
    }
}
