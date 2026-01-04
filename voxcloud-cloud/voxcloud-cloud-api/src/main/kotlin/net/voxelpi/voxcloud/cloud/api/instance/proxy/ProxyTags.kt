package net.voxelpi.voxcloud.cloud.api.instance.proxy

import net.kyori.adventure.key.Key

public object ProxyTags {

    /**
     * Tag that indicates if a proxy is a proxy.
     * Every proxy has this tag.
     */
    public val PROXY: Key = Key.key("voxcloud", "proxy")
}
