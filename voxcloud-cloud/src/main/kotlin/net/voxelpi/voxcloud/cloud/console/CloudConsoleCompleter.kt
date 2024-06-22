package net.voxelpi.voxcloud.cloud.console

import net.voxelpi.voxcloud.cloud.command.CloudCommandManager
import org.jline.reader.Candidate
import org.jline.reader.Completer
import org.jline.reader.LineReader
import org.jline.reader.ParsedLine

class CloudConsoleCompleter(
    private val console: CloudConsole,
    private val commandManager: CloudCommandManager,
) : Completer {

    override fun complete(reader: LineReader, line: ParsedLine, candidates: MutableList<Candidate>) {
        val suggestions = commandManager.suggestionFactory().suggestImmediately(console, line.line())
        candidates += suggestions.list().map { Candidate(it.suggestion()) }
    }
}
