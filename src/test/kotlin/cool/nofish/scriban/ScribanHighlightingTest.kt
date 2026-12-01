package cool.nofish.scriban

import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import cool.nofish.scriban.highlighting.ScribanSyntaxHighlighter
import cool.nofish.scriban.lexer.ScribanLexer
import cool.nofish.scriban.lexer.ScribanTokenTypes.BLOCK_COMMENT
import cool.nofish.scriban.lexer.ScribanTokenTypes.BUILTIN_FUNCTION
import cool.nofish.scriban.lexer.ScribanTokenTypes.EMBED_START
import cool.nofish.scriban.lexer.ScribanTokenTypes.ESCAPE
import cool.nofish.scriban.lexer.ScribanTokenTypes.FUNCTION_CALL
import cool.nofish.scriban.lexer.ScribanTokenTypes.FUNCTION_DECLARATION
import cool.nofish.scriban.lexer.ScribanTokenTypes.KEYWORD
import cool.nofish.scriban.lexer.ScribanTokenTypes.NUMBER
import cool.nofish.scriban.lexer.ScribanTokenTypes.STRING
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScribanHighlightingTest {
    private val highlighter = ScribanSyntaxHighlighter()

    @Test
    fun `maps scriban tokens to platform colors`() {
        assertArrayEquals(
            arrayOf(DefaultLanguageHighlighterColors.KEYWORD),
            highlighter.getTokenHighlights(KEYWORD)
        )
        assertArrayEquals(
            arrayOf(DefaultLanguageHighlighterColors.FUNCTION_CALL),
            highlighter.getTokenHighlights(BUILTIN_FUNCTION)
        )
        assertArrayEquals(
            arrayOf(DefaultLanguageHighlighterColors.FUNCTION_DECLARATION),
            highlighter.getTokenHighlights(FUNCTION_DECLARATION)
        )
        assertArrayEquals(
            arrayOf(DefaultLanguageHighlighterColors.FUNCTION_CALL),
            highlighter.getTokenHighlights(FUNCTION_CALL)
        )
        assertArrayEquals(
            arrayOf(DefaultLanguageHighlighterColors.NUMBER),
            highlighter.getTokenHighlights(NUMBER)
        )
        assertArrayEquals(
            arrayOf(DefaultLanguageHighlighterColors.STRING),
            highlighter.getTokenHighlights(STRING)
        )
        assertArrayEquals(
            arrayOf(DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE),
            highlighter.getTokenHighlights(ESCAPE)
        )
        assertArrayEquals(
            arrayOf(DefaultLanguageHighlighterColors.BLOCK_COMMENT),
            highlighter.getTokenHighlights(BLOCK_COMMENT)
        )
        assertArrayEquals(
            arrayOf(ScribanSyntaxHighlighter.EMBED_DELIMITER),
            highlighter.getTokenHighlights(EMBED_START)
        )
    }

    @Test
    fun `provides a scriban lexer`() {
        assertTrue(highlighter.highlightingLexer is ScribanLexer)
    }
}
