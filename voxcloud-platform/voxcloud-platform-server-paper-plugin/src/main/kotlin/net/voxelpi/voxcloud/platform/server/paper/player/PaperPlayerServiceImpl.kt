package net.voxelpi.voxcloud.platform.server.paper.player

import net.voxelpi.voxcloud.platform.server.paper.api.player.PaperPlayerService
import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.plugin.Plugin
import java.util.UUID

class PaperPlayerServiceImpl(
    private val plugin: Plugin,
) : PaperPlayerService, Listener {

    init {
        plugin.server.pluginManager.registerEvents(this, plugin)
    }

    override fun player(uniqueId: UUID): PaperPlayerImpl? {
        val paperPlayer = plugin.server.getPlayer(uniqueId) ?: return null
        return PaperPlayerImpl(paperPlayer)
    }

    override fun player(username: String): PaperPlayerImpl? {
        val paperPlayer = plugin.server.getPlayerExact(username) ?: return null
        return PaperPlayerImpl(paperPlayer)
    }

    override fun player(paperPlayer: Player): PaperPlayerImpl {
        return PaperPlayerImpl(paperPlayer)
    }
}
