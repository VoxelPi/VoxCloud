package net.voxelpi.voxcloud.cloud.api.entity

public sealed interface CloudEntityCategory {

    public val id: String

    @JvmRecord
    public data class Identified(
        override val id: String,
    ) : CloudEntityCategory

    @JvmRecord
    public data class Singleton(
        override val id: String,
    ) : CloudEntityCategory
}
