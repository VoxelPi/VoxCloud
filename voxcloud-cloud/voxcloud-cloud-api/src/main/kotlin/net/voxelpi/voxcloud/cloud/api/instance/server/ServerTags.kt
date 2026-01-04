package net.voxelpi.voxcloud.cloud.api.instance.server

import net.kyori.adventure.key.Key

public object ServerTags {

    /**
     * Tag that indicates if a server is open.
     * Open servers are servers that players can join via normal means.
     */
    public val OPEN: Key = Key.key("voxcloud", "temp/open")

    /**
     * Tag that indicates if a server is a lobby.
     * Lobby servers are servers where players are send to when they connect.
     */
    public val LOBBY: Key = Key.key("voxcloud", "lobby")

    /**
     * Tag that indicates if a server is a server.
     * Every server has this tag.
     */
    public val SERVER: Key = Key.key("voxcloud", "server")
}
