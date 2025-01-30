package net.voxelpi.voxcloud.cloud.api.controller

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId
import net.voxelpi.voxcloud.cloud.api.storage.property.ObjectPropertyDataType
import net.voxelpi.voxcloud.cloud.api.storage.property.Property
import kotlin.reflect.typeOf

public object ControllerProperties {

    /**
     * The [CloudId] of the controller.
     */
    public val ID: Property<CloudId> = Property(Key.key("voxcloud", "controller/id"), ObjectPropertyDataType(typeOf<CloudId>()))
}
