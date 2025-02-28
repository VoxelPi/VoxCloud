package net.voxelpi.voxcloud.cloud.api.storage.tag

import net.kyori.adventure.key.Key
import net.voxelpi.voxcloud.cloud.api.CloudId

public interface Tag {

    public val id: Key

    public fun entries(): Set<CloudId>

    public val size: Int

    public operator fun contains(cloudId: CloudId): Boolean

    public companion object {

        /**
         * Creates a persistent tag.
         * @param namespace The namespace of the tag.
         * @param name The name of the tag.
         */
        public fun persistent(namespace: String, name: String): Key {
            return Key.key(namespace, name)
        }

        /**
         * Creates an ephemeral tag. Ephemeral tag name start with 'temp/'.
         * @param namespace The namespace of the tag.
         * @param name The name of the tag.
         */
        public fun ephemeral(namespace: String, name: String): Key {
            return Key.key(namespace, "temp/$name")
        }
    }
}
