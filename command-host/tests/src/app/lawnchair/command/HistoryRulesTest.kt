package app.lawnchair.command

import app.lawnchair.util.ResourceTexts
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** The lines that never reach the history. */
class HistoryRulesTest {

    @Before
    fun installTexts() = ResourceTexts.install()

    private fun keeps(line: String, history: List<String> = emptyList()): Boolean {
        val action = CommandEngine.analyze(line, emptyList(), emptyList(), true, CustomActions.DEFAULTS, emptyList(), CommandExtras(history = history)).action
        return HistoryRules.keeps(requireNotNull(action) { line }, line)
    }

    @Test fun anOrdinaryLineIsKept() {
        assertTrue(keeps("calc 1+1"))
        assertTrue(keeps("calc 1+1; calc 2+2"))
    }

    @Test fun repeatAndRecallAreNotKept() {
        val history = listOf("calc 1+1")
        assertFalse(keeps("!!", history))
        assertFalse(keeps("!1", history))
        assertFalse(keeps("!ca", history))
    }

    @Test fun aSecretIsNotKeptAloneOrInAChain() {
        assertFalse(keeps("export A=segredo"))
        assertFalse(keeps("calc 1+1; export A=segredo"))
        assertFalse(keeps("export A=segredo && calc 1+1"))
        val setup = CommandAction.AiSetup(null, "sk-segredo", null)
        assertFalse(HistoryRules.keeps(setup, "ia chave"))
        val calc = CommandAction.Chain(listOf(setup), listOf("ia chave"))
        assertFalse(HistoryRules.keeps(CommandAction.Chain(listOf(calc), listOf("ia chave")), "calc 1; ia chave"))
    }

    @Test fun aPastedThemeOrWidgetIsNotKept() {
        assertFalse(HistoryRules.keeps(ImportAction.Widget("{}", "Clock"), "{}"))
        assertFalse(keeps("{\n  \"animation\": \"snow\"\n}"))
    }
}
