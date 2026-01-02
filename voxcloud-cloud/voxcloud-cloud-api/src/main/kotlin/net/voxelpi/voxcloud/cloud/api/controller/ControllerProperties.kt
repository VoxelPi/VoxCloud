package net.voxelpi.voxcloud.cloud.api.controller

import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.entity.property.data.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.entity.property.data.Property
import kotlin.reflect.typeOf

public object ControllerProperties {

    /**
     * The [CloudId] of the controller.
     */
    public val ID: Property<CloudId> = Property.ephemeral("voxcloud", "controller/id", ObjectPropertyDataType(typeOf<CloudId>()))
}
