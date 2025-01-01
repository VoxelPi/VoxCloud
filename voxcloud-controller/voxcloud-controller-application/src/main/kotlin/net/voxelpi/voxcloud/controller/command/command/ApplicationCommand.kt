package net.voxelpi.voxcloud.controller.command.command

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.future.future
import kotlinx.coroutines.launch
import net.voxelpi.event.annotation.Subscribe
import net.voxelpi.voxcloud.controller.command.CommandsRegistrationEvent
import net.voxelpi.voxcloud.controller.util.PaperMCDownloadsAPI
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.kotlin.extension.suggestionProvider
import org.incendo.cloud.parser.standard.StringParser
import org.incendo.cloud.suggestion.Suggestion
import org.incendo.cloud.suggestion.SuggestionProvider

class ApplicationCommand {

    @OptIn(DelicateCoroutinesApi::class)
    @Subscribe
    fun handle(event: CommandsRegistrationEvent) {
        val cloud = event.cloud
        val commandManager = event.commandManager

        commandManager.buildAndRegister("application") {
            literal("info")
            required("project", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.suggestingStrings(cloud.applicationService.supportedProjects())
            }

            handler { context ->
                val project: String = context["project"]

                cloud.coroutineScope.launch {
                    val info = PaperMCDownloadsAPI.projectInformation(project)
                    context.sender().sendMessage("Versions: ${info.versions}")
                }
            }
        }

        commandManager.buildAndRegister("application") {
            literal("install")
            required("project", StringParser.stringParser()) {
                suggestionProvider = SuggestionProvider.suggestingStrings(cloud.applicationService.supportedProjects())
            }
            required("version", StringParser.stringParser()) {
                suggestionProvider { context, _ ->
                    val project: String = context["project"]
                    GlobalScope.future { cloud.applicationService.supportedVersions(project).map { Suggestion.suggestion(it) } }
                }
            }

            flag("experimental", aliases = arrayOf("e"))

            handler { context ->
                val project: String = context["project"]
                val version: String = context["version"]
                val experimental: Boolean = context.flags().isPresent("experimental")

                GlobalScope.launch {
                    cloud.applicationService.installProjectVersion(project, version, experimental)
                }
            }
        }
    }
}
