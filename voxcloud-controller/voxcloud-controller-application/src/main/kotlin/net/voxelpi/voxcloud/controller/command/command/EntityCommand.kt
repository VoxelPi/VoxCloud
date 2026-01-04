package net.voxelpi.voxcloud.controller.command.command

import kotlinx.coroutines.runBlocking
import net.kyori.adventure.key.Key
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.cloud.api.entity.AsyncCloudEntity
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import net.voxelpi.voxcloud.controller.command.parser.cloudEntityCategoryParser
import net.voxelpi.voxcloud.controller.command.parser.cloudEntityParser
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.parser.standard.StringArrayParser.stringArrayParser

class EntityCommand {

    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val controller = event.controller
        val commandManager = event.commandManager

        commandManager.buildAndRegister("entity") {
            required("category", cloudEntityCategoryParser())
            required("entity", cloudEntityParser())

            handler { context ->
                val entity: AsyncCloudEntity = context["entity"]

                runBlocking {
                    val properties = entity.properties.state()
                    val tags = entity.tags.state()
                    context.sender().sendMessage("The ${entity.category.id} ${entity.id} has ${tags.size} tags: ${tags.data.joinToString(", ")}")
                    if (properties.data.isEmpty()) {
                        context.sender().sendMessage("The ${entity.category.id} ${entity.id} has 0 properties")
                    } else {
                        context.sender().sendMessage("The ${entity.category.id} ${entity.id} has ${properties.data.size} properties:\n${properties.data.entries.joinToString("\n") { "                 - ${it.key}: ${it.value}" }}")
                    }
                }
            }

            registerCopy("info") {}
        }

        commandManager.buildAndRegister("entity") {
            required("category", cloudEntityCategoryParser())
            required("entity", cloudEntityParser())
            literal("property")

            handler { context ->
                val entity: AsyncCloudEntity = context["entity"]

                runBlocking {
                    val properties = entity.properties.state()
                    if (properties.data.isEmpty()) {
                        context.sender().sendMessage("The ${entity.category.id} ${entity.id} has 0 properties")
                    } else {
                        context.sender().sendMessage("The ${entity.category.id} ${entity.id} has ${properties.data.size} properties: ${properties.data.entries.joinToString("\n") { "  - ${it.key}: ${it.value}" }}")
                    }
                }
            }

            registerCopy("list") {}
        }

        commandManager.buildAndRegister("entity") {
            required("category", cloudEntityCategoryParser())
            required("entity", cloudEntityParser())
            literal("tag")
            literal("add")
            required("tags", stringArrayParser())

            handler { context ->
                val entity: AsyncCloudEntity = context["entity"]
                val tags = context.get<Array<String>>("tags").filter(Key::parseable).map(Key::key)

                runBlocking {
                    entity.tags.addAll(tags)
                    context.sender().sendMessage("Added ${tags.size} tags to ${entity.category.id} ${entity.id}: ${tags.joinToString(", ")}")
                }
            }
        }

        commandManager.buildAndRegister("entity") {
            required("category", cloudEntityCategoryParser())
            required("entity", cloudEntityParser())
            literal("tag")
            literal("remove")
            required("tags", stringArrayParser())

            handler { context ->
                val entity: AsyncCloudEntity = context["entity"]
                val tags = context.get<Array<String>>("tags").filter(Key::parseable).map(Key::key)

                runBlocking {
                    entity.tags.removeAll(tags)
                    context.sender().sendMessage("Removed ${tags.size} tags to ${entity.category.id} ${entity.id}: ${tags.joinToString(", ")}")
                }
            }
        }

        commandManager.buildAndRegister("entity") {
            required("category", cloudEntityCategoryParser())
            required("entity", cloudEntityParser())
            literal("tag")

            handler { context ->
                val entity: AsyncCloudEntity = context["entity"]

                runBlocking {
                    val tags = entity.tags.state()
                    context.sender().sendMessage("The ${entity.category.id} ${entity.id} has ${tags.size} tags: ${tags.data.joinToString(", ")}")
                }
            }

            registerCopy("list") {}
        }
    }
}
