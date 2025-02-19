package net.voxelpi.voxcloud.cloud

import io.leangen.geantyref.TypeToken
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.moonshine.Moonshine
import net.kyori.moonshine.strategy.StandardPlaceholderResolverStrategy
import net.kyori.moonshine.strategy.supertype.StandardSupertypeThenInterfaceSupertypeStrategy
import net.voxelpi.mclib.api.message.AudienceMessageSender
import net.voxelpi.mclib.api.message.ConfigurateMessageSource
import net.voxelpi.mclib.api.message.MCLibReceiverLocatorResolver
import net.voxelpi.mclib.api.message.MiniMessageMessageRenderer
import net.voxelpi.mclib.api.storage.ConfigurateWrapper
import net.voxelpi.voxcloud.cloud.api.CloudNode
import net.voxelpi.voxcloud.cloud.api.message.placeholder.weightedVoxCloudPlaceholderResolvers
import net.voxelpi.voxcloud.cloud.message.CloudMessageService

abstract class CloudNodeImpl : CloudNode {

    /**
     * The configuration.
     */
    abstract val config: CloudConfig

    /**
     * The language configuration.
     */
    abstract val lang: ConfigurateWrapper

    /**
     * The message service.
     */
    abstract val messageService: CloudMessageService

    protected inline fun <reified M : CloudMessageService> createMessageService(): M {
        return Moonshine.builder<M, Audience>(TypeToken.get(M::class.java))
            .receiverLocatorResolver(MCLibReceiverLocatorResolver(), 0)
            .sourced(ConfigurateMessageSource(lang.config))
            .rendered(
                MiniMessageMessageRenderer(
                    listOf(
                        Placeholder.component("prefix", MiniMessage.miniMessage().deserialize(lang.config.node("prefix").getString("")))
                    )
                )
            )
            .sent(AudienceMessageSender())
            .resolvingWithStrategy(StandardPlaceholderResolverStrategy(StandardSupertypeThenInterfaceSupertypeStrategy(true)))
            .weightedVoxCloudPlaceholderResolvers(1)
            .create(this::class.java.classLoader)
    }
}
