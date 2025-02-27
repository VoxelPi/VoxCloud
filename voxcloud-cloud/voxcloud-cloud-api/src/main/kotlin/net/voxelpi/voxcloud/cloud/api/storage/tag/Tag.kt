package net.voxelpi.voxcloud.cloud.api.storage.tag

import net.kyori.adventure.key.Key

public object Tag {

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
