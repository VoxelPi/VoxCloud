package net.voxelpi.voxcloud.cloud.api.entity

public object CloudEntityCategories {

    public val PLAYER: CloudEntityCategory.Identified = CloudEntityCategory.Identified("player")

    public val SERVER: CloudEntityCategory.Identified = CloudEntityCategory.Identified("server")

    public val PROXY: CloudEntityCategory.Singleton = CloudEntityCategory.Singleton("proxy")

    public val CONTROLLER: CloudEntityCategory.Singleton = CloudEntityCategory.Singleton("controller")
}
