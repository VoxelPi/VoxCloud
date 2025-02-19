package net.voxelpi.voxcloud.cloud.api.message.placeholder

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.moonshine.placeholder.ConclusionValue
import net.kyori.moonshine.placeholder.ConclusionValue.conclusionValue
import net.kyori.moonshine.placeholder.ContinuanceValue
import net.kyori.moonshine.placeholder.ContinuanceValue.continuanceValue
import net.kyori.moonshine.placeholder.IPlaceholderResolver
import net.kyori.moonshine.util.Either
import net.voxelpi.voxcloud.cloud.api.CloudId
import java.lang.reflect.Method
import java.lang.reflect.Type

public object CloudIdPlaceholderResolver : IPlaceholderResolver<Audience, CloudId, Component> {

    override fun resolve(
        placeholderName: String,
        value: CloudId?,
        receiver: Audience?,
        owner: Type,
        method: Method,
        parameters: Array<out Any?>,
    ): Map<String, Either<ConclusionValue<out Component>, ContinuanceValue<*>>> {
        return mapOf(
            placeholderName to Either.left(conclusionValue(Component.text(value?.name ?: "---"))),
            "${placeholderName}_name" to Either.right(continuanceValue(value?.name ?: "---", String::class.java)),
            "${placeholderName}_uuid" to Either.right(continuanceValue(value?.uniqueId?.toString() ?: "---", String::class.java)),
            "${placeholderName}_qualifier" to Either.right(continuanceValue(value?.qualifier ?: "---", String::class.java)),
        )
    }
}
