package net.voxelpi.voxcloud.cloud

import io.leangen.geantyref.TypeToken
import kotlinx.coroutines.CoroutineScope
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.moonshine.Moonshine
import net.kyori.moonshine.strategy.StandardPlaceholderResolverStrategy
import net.kyori.moonshine.strategy.supertype.StandardSupertypeThenInterfaceSupertypeStrategy
import net.voxelpi.event.EventScope
import net.voxelpi.event.eventScope
import net.voxelpi.mclib.api.message.AudienceMessageSender
import net.voxelpi.mclib.api.message.ConfigurateMessageSource
import net.voxelpi.mclib.api.message.MCLibReceiverLocatorResolver
import net.voxelpi.mclib.api.message.MiniMessageMessageRenderer
import net.voxelpi.mclib.api.storage.ConfigurateWrapper
import net.voxelpi.voxcloud.cloud.api.Node
import net.voxelpi.voxcloud.cloud.api.message.placeholder.weightedVoxCloudPlaceholderResolvers
import net.voxelpi.voxcloud.cloud.cache.RedisCloudCache
import net.voxelpi.voxcloud.cloud.link.RabbitMQCloudLink
import net.voxelpi.voxcloud.cloud.message.CloudMessageService
import net.voxelpi.voxcloud.cloud.vault.HikariCloudVault

abstract class NodeImpl : Node {

    override val eventScope: EventScope = eventScope()

    /**
     * The coroutine scope of the node.
     */
    abstract val coroutineScope: CoroutineScope

    abstract override val link: RabbitMQCloudLink

    abstract override val vault: HikariCloudVault

    abstract override val cache: RedisCloudCache

    abstract override val cloud: CloudContextImpl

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
