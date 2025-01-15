package net.voxelpi.voxcloud.controller.api.artifact

/**
 * Manages all artifacts.
 */
public interface ArtifactService {

    /**
     * Returns the artifact source with the given [id].
     */
    public fun artifactSource(id: String): ArtifactSource<*>?

    /**
     * Returns all known artifact sources.
     */
    public fun artifactSources(): Collection<ArtifactSource<*>>

    /**
     * Returns the registered artifact with the given [id].
     */
    public fun artifact(id: String): Artifact<*>?

    /**
     * Return all currently registered artifacts.
     */
    public fun artifacts(): Collection<Artifact<*>>
}
