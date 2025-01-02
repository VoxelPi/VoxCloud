package net.voxelpi.voxcloud.cloud.api.vault

import javax.sql.DataSource

public interface CloudVault {

    public val dataSource: DataSource
}
