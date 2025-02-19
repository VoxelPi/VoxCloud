package net.voxelpi.voxcloud.cloud.api.message.placeholder

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.moonshine.MoonshineBuilder
import net.voxelpi.mclib.api.extension.weightedPlaceholderResolver
import net.voxelpi.mclib.api.message.placeholder.weightedMCLibPlaceholderResolvers

public fun <T> MoonshineBuilder.Resolved<T, Audience, String, Component, Component>.weightedVoxCloudPlaceholderResolvers(
    weight: Int,
): MoonshineBuilder.Resolved<T, Audience, String, Component, Component> {
    return this
        .weightedMCLibPlaceholderResolvers(weight)
        .weightedPlaceholderResolver(CloudIdPlaceholderResolver, weight)
}
