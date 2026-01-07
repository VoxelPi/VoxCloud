package net.voxelpi.voxcloud.proxy.api

import net.voxelpi.voxcloud.proxy.api.link.ProxyCloudLink
import net.voxelpi.voxcloud.tether.api.TetherAccess

public interface ProxyTetherAccess : TetherAccess {

    /**
     * The proxy of this tether.
     */
    public val proxy: ProxyContext

    override val link: ProxyCloudLink

    override val instance: ProxyContext
        get() = proxy
}
