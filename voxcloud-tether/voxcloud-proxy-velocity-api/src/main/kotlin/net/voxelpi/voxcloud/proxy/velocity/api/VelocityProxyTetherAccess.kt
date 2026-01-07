package net.voxelpi.voxcloud.proxy.velocity.api

import net.voxelpi.voxcloud.proxy.api.ProxyTetherAccess

public interface VelocityProxyTetherAccess : ProxyTetherAccess {

    override val proxy: VelocityProxyContext
}
