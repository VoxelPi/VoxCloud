package net.voxelpi.voxcloud.proxy.velocity.player

import com.velocitypowered.api.event.Continuation
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.connection.DisconnectEvent
import com.velocitypowered.api.event.connection.LoginEvent
import com.velocitypowered.api.proxy.Player
import com.velocitypowered.api.proxy.ProxyServer
import kotlinx.coroutines.runBlocking
import net.voxelpi.mclib.api.profile.MinecraftProfileSnapshot
import net.voxelpi.mclib.proxy.velocity.api.util.minecraftProfile
import net.voxelpi.voxcloud.cloud.api.instance.InstancePlayerInfo
import net.voxelpi.voxcloud.cloud.api.instance.InstanceProperties
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherImpl
import net.voxelpi.voxcloud.proxy.velocity.VelocityProxyTetherPlugin
import net.voxelpi.voxcloud.proxy.velocity.api.player.VelocityPlayerService
import java.time.Duration
import java.time.Instant
import java.util.UUID
import kotlin.jvm.optionals.getOrElse

class VelocityPlayerServiceImpl(
    private val tether: VelocityProxyTetherImpl,
    private val proxy: ProxyServer,
    private val plugin: VelocityProxyTetherPlugin,
) : VelocityPlayerService {

    init {
        proxy.eventManager.register(plugin, this)
    }

    override fun player(uniqueId: UUID): VelocityPlayerImpl? {
        val velocityPlayer = proxy.getPlayer(uniqueId).getOrElse { return null }
        return VelocityPlayerImpl(velocityPlayer)
    }

    override fun player(username: String): VelocityPlayerImpl? {
        val velocityPlayer = proxy.getPlayer(username).getOrElse { return null }
        return VelocityPlayerImpl(velocityPlayer)
    }

    override fun player(velocityPlayer: Player): VelocityPlayerImpl {
        return VelocityPlayerImpl(velocityPlayer)
    }

    override fun players(): Collection<VelocityPlayerImpl> {
        return proxy.allPlayers.map(this::player)
    }

    @Subscribe
    fun handle(event: LoginEvent, continuation: Continuation) {
        proxy.scheduler.buildTask(plugin) { _ ->
            runBlocking {
                try {
                    plugin.tether.minecraftProfileProvider.saveProfileSnapshot(MinecraftProfileSnapshot(event.player.gameProfile.minecraftProfile(), Instant.now()))
                } catch (exception: Exception) {
                    plugin.logger.error("Unable to save player profile", exception)
                } finally {
                    continuation.resume()
                }
            }
        }.schedule()
        proxy.scheduler.buildTask(plugin) { _ ->
            runBlocking {
                tether.instance.properties[InstanceProperties.PLAYERS] = proxy.allPlayers.map { InstancePlayerInfo(it.uniqueId, it.username) }
            }
        }.delay(Duration.ofMillis(50)).schedule()
    }

    @Subscribe
    fun handle(event: DisconnectEvent) {
        proxy.scheduler.buildTask(plugin) { _ ->
            runBlocking {
                tether.instance.properties[InstanceProperties.PLAYERS] = proxy.allPlayers.map { InstancePlayerInfo(it.uniqueId, it.username) }
            }
        }.delay(Duration.ofMillis(50)).schedule()
    }
}
