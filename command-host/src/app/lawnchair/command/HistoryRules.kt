package app.lawnchair.command

/** Which typed lines may be kept: history, usage counts, statistics and what goes to the watch. */
object HistoryRules {

    fun keeps(action: CommandAction, line: String): Boolean {
        // "!!", "!3" and "!ab" are not kept: the command they repeated stays the last one.
        if (line.trim() == BuiltInCommand.REPEAT || line.trimStart().startsWith(BuiltInCommand.RECALL)) return false
        return keeps(action)
    }

    /** A chain is kept only when every one of its steps would be on its own. */
    private fun keeps(action: CommandAction): Boolean = when (action) {
        is CommandAction.Chain -> action.steps.all { keeps(it) }

        // The line of an import may be a whole JSON, and the history is one entry per line.
        is ImportAction.Theme, is ImportAction.Widget, is CommandAction.ImportCommands, is CommandAction.ImportRoutines -> false

        // The line carries the key of the AI.
        is CommandAction.AiSetup -> false

        // A variable holds what the user chose to keep apart: an address, a code.
        is CommandAction.SetVariable -> false

        else -> true
    }
}
