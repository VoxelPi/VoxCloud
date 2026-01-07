package net.voxelpi.voxcloud.server.api

import net.voxelpi.voxcloud.server.api.link.ServerCloudLink
import net.voxelpi.voxcloud.tether.api.TetherAccess

public interface ServerTetherAccess : TetherAccess {

    /**
     * The server of this tether.
     */
    public val server: ServerContext

    override val link: ServerCloudLink

    override val instance: ServerContext
        get() = server
}
