package net.voxelpi.voxcloud.cloud.service

interface CloudServiceTemplate {

    /**
     * The id of the template.
     */
    val id: String

    /**
     * The name of the template.
     */
    val name: String

    /**
     * The includes of the template.
     */
    val includes: List<String>
}
