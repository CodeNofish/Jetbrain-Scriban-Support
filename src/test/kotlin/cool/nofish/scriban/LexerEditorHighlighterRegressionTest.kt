package cool.nofish.scriban

import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.openapi.editor.ex.util.LexerEditorHighlighter
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import cool.nofish.scriban.highlighting.ScribanSyntaxHighlighter
import cool.nofish.scriban.lexer.ScribanLexerMode
import java.io.File

class LexerEditorHighlighterRegressionTest : BasePlatformTestCase() {
    fun testDemoTemplates() {
        for (name in listOf("1.scriban", "2.scriban", "3.sbn")) {
            val text = File("demo", name).readText()
            for (mode in ScribanLexerMode.values()) {
                assertHighlighted(text, mode)
            }
        }
    }

    fun testLargeTemplateWithFunctions() {
        val text = buildString {
            appendLine("func calculate_tax(amount, rate = 0.1)")
            appendLine("    ret amount * rate")
            appendLine("end")
            repeat(2200) { index ->
                appendLine("line $index: {{ amount | calculate_tax rate:0.13 | math.round 2 }}")
                appendLine("{{ string.upcase \"row $index\" }} {{ date.now | date.to_string \"%Y\" }}")
            }
        }

        assertHighlighted(text, ScribanLexerMode.SCRIPT)
        assertHighlighted(text, ScribanLexerMode.TEXT)
    }

    fun testAllLexerModes() {
        val text = "hello {{ x }} world"
        for (mode in ScribanLexerMode.values()) {
            assertHighlighted(text, mode)
        }
    }

    private fun assertHighlighted(text: String, mode: ScribanLexerMode) {
        val highlighter = LexerEditorHighlighter(
            ScribanSyntaxHighlighter(mode),
            EditorColorsManager.getInstance().globalScheme
        )
        highlighter.setText(text)
    }
}
