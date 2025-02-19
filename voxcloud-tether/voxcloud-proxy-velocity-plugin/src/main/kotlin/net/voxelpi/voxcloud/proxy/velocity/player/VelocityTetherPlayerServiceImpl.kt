package net.voxelpi.voxcloud.proxy.velocity.player

import com.velocitypowered.api.event.Continuation
import com.velocitypowered.api.event.PostOrder
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.connection.DisconnectEvent
import com.velocitypowered.api.event.connection.LoginEvent
import com.velocitypowered.api.event.player.ServerPostConnectEvent
import com.velocitypowered.api.proxy.Player
import com.velocitypowered.api.proxy.ProxyServer
import kotlinx.coroutines.runBlocking
import net.kyori.adventure.key.Key
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.mclib.proxy.velocity.api.util.minecraftProfile
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.cloud.api.player.PlayerProperties
import net.voxelpi.voxcloud.cloud.api.storage.property.MonitoredPropertyMap
import net.voxelpi.voxcloud.cloud.api.storage.tag.MonitoredTagSet
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherPlugin
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityTetherPlayerService
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.jvm.optionals.getOrElse

class VelocityTetherPlayerServiceImpl(
    private val tether: VelocityProxyTetherImpl,
    private val proxy: ProxyServer,
    private val plugin: VelocityProxyTetherPlugin,
) : VelocityTetherPlayerService {

    private val players: MutableMap<UUID, VelocityTetherPlayerImpl> = mutableMapOf()

    init {
        proxy.eventManager.register(plugin, this)
    }

    override fun player(uniqueId: UUID): VelocityTetherPlayerImpl? {
        return players[uniqueId]
    }

    override fun player(username: String): VelocityTetherPlayerImpl? {
        val velocityPlayer = proxy.getPlayer(username).getOrElse { return null }
        return players[velocityPlayer.uniqueId]
    }

    override fun player(velocityPlayer: Player): VelocityTetherPlayerImpl {
        return players[velocityPlayer.uniqueId]!!
    }

    override fun players(): Collection<VelocityTetherPlayerImpl> {
        return players.values
    }

    @Subscribe
    fun handle(event: LoginEvent, continuation: Continuation) {
        proxy.scheduler.buildTask(plugin) { _ ->
            runBlocking {
                try {
                    // Create player data.
                    // TODO: Load persistent player data from cloud vault.
                    val uniqueId = event.player.uniqueId
                    val profile = event.player.gameProfile.minecraftProfile()
                    val profileSnapshot = MinecraftProfileSnapshot(profile, Instant.now())
                    val properties = MonitoredPropertyMap.create(tether.cloudCache, "player:$uniqueId:properties") {
                        this[PlayerProperties.MINECRAFT_PROFILE] = profile
                        this[PlayerProperties.PROXY] = tether.id
                    }
                    val tags = MonitoredTagSet.create(tether.cloudCache, "player:$uniqueId:tags", setOf(Key.key("voxcloud", "test")), false)
                    val player = VelocityTetherPlayerImpl(tether, event.player, properties, tags, tether.cloudLink)
                    players[player.uniqueId] = player

                    // Save player profile.
                    plugin.tether.minecraftProfileProvider.saveProfileSnapshot(profileSnapshot)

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
                tether.instance.properties[InstanceProperties.PLAYERS] = proxy.allPlayers.map { InstancePlayerInfo(it.uniqueId, it.username) }
            }
        }.delay(Duration.ofMillis(50)).schedule()
    }

    @Subscribe
    fun handle(event: DisconnectEvent) {
        players.remove(event.player.uniqueId)?.cleanup()
        tether.cloudCache.connection.sync().del(
            "player:${event.player.uniqueId}:properties",
            "player:${event.player.uniqueId}:tags",
        )

        proxy.scheduler.buildTask(plugin) { _ ->
            runBlocking {
                tether.instance.properties[InstanceProperties.PLAYERS] = proxy.allPlayers.map { InstancePlayerInfo(it.uniqueId, it.username) }
            }
        }.delay(Duration.ofMillis(50)).schedule()
    }

    @Suppress("UnstableApiUsage")
    @Subscribe(order = PostOrder.FIRST)
    fun handle(event: ServerPostConnectEvent) {
        val player = tether.tetherPlayerService.player(event.player)
        val server = tether.serverAdapterService.adapter(event.player.currentServer.get().server).server
        runBlocking {
            player.properties[PlayerProperties.SERVER] = server.id
        }
    }
}
