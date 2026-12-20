package net.voxelpi.voxcloud.controller.api.artifact

import net.voxelpi.voxcloud.cloud.api.CloudId

public sealed interface ArtifactConsumer {

    @JvmRecord
    public data class Tag(val id: String) : ArtifactConsumer

    public data object ProxyTemplate : ArtifactConsumer

    @JvmRecord
    public data class ServerTemplate(val id: String) : ArtifactConsumer

    @JvmRecord
    public data class ProxyInstance(val id: CloudId) : ArtifactConsumer

    @JvmRecord
    public data class ServerInstance(val id: CloudId) : ArtifactConsumer
}
