package cool.nofish.scriban

import com.intellij.psi.tree.IElementType
import cool.nofish.scriban.lexer.ScribanLexer
import cool.nofish.scriban.lexer.ScribanLexerMode
import cool.nofish.scriban.lexer.ScribanTokenTypes.BLOCK_COMMENT
import cool.nofish.scriban.lexer.ScribanTokenTypes.BOOLEAN
import cool.nofish.scriban.lexer.ScribanTokenTypes.BUILTIN_FUNCTION
import cool.nofish.scriban.lexer.ScribanTokenTypes.EMBED_END
import cool.nofish.scriban.lexer.ScribanTokenTypes.EMBED_START
import cool.nofish.scriban.lexer.ScribanTokenTypes.ESCAPE
import cool.nofish.scriban.lexer.ScribanTokenTypes.FUNCTION_CALL
import cool.nofish.scriban.lexer.ScribanTokenTypes.FUNCTION_DECLARATION
import cool.nofish.scriban.lexer.ScribanTokenTypes.HOST_ATTRIBUTE
import cool.nofish.scriban.lexer.ScribanTokenTypes.HOST_COMMENT
import cool.nofish.scriban.lexer.ScribanTokenTypes.HOST_KEYWORD
import cool.nofish.scriban.lexer.ScribanTokenTypes.HOST_STRING
import cool.nofish.scriban.lexer.ScribanTokenTypes.HOST_TAG
import cool.nofish.scriban.lexer.ScribanTokenTypes.HOST_TEXT
import cool.nofish.scriban.lexer.ScribanTokenTypes.IDENTIFIER
import cool.nofish.scriban.lexer.ScribanTokenTypes.KEYWORD
import cool.nofish.scriban.lexer.ScribanTokenTypes.LBRACE
import cool.nofish.scriban.lexer.ScribanTokenTypes.LBRACKET
import cool.nofish.scriban.lexer.ScribanTokenTypes.LINE_COMMENT
import cool.nofish.scriban.lexer.ScribanTokenTypes.LPAREN
import cool.nofish.scriban.lexer.ScribanTokenTypes.NUMBER
import cool.nofish.scriban.lexer.ScribanTokenTypes.RBRACE
import cool.nofish.scriban.lexer.ScribanTokenTypes.RBRACKET
import cool.nofish.scriban.lexer.ScribanTokenTypes.RPAREN
import cool.nofish.scriban.lexer.ScribanTokenTypes.STRING
import cool.nofish.scriban.lexer.ScribanTokenTypes.SYMBOL
import cool.nofish.scriban.lexer.ScribanTokenTypes.WHITESPACE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ScribanLexerTest {
    @Test
    fun `script keywords booleans numbers and symbols`() {
        assertEquals(
            listOf(
                KEYWORD to "func", WHITESPACE to " ", FUNCTION_DECLARATION to "x", WHITESPACE to " ",
                SYMBOL to "=", WHITESPACE to " ", NUMBER to "12.5", WHITESPACE to " ",
                SYMBOL to "+", WHITESPACE to " ", BOOLEAN to "true"
            ),
            tokenize("func x = 12.5 + true", ScribanLexerMode.SCRIPT).tokens
        )
    }

    @Test
    fun `script comments and braces`() {
        assertEquals(
            listOf(
                BLOCK_COMMENT to "## doc ##", WHITESPACE to "\n",
                LINE_COMMENT to "# note", WHITESPACE to "\n",
                LPAREN to "(", IDENTIFIER to "x", RPAREN to ")", WHITESPACE to " ",
                LBRACKET to "[", IDENTIFIER to "y", RBRACKET to "]", WHITESPACE to " ",
                LBRACE to "{", IDENTIFIER to "z", RBRACE to "}"
            ),
            tokenize("## doc ##\n# note\n(x) [y] {z}", ScribanLexerMode.SCRIPT).tokens
        )
    }

    @Test
    fun `script strings and escapes`() {
        assertEquals(
            listOf(
                STRING to "\"", STRING to "a", ESCAPE to "\\n", STRING to "b", STRING to "\"",
                WHITESPACE to " ",
                STRING to "`", STRING to "c", ESCAPE to "``", STRING to "d", STRING to "`"
            ),
            tokenize("\"a\\nb\" `c``d`", ScribanLexerMode.SCRIPT).tokens
        )
    }

    @Test
    fun `text mode embeds scripts and template comments`() {
        assertEquals(
            listOf(
                HOST_TEXT to "hello ", EMBED_START to "{{~", WHITESPACE to " ", IDENTIFIER to "x",
                WHITESPACE to " ", EMBED_END to "~}}", HOST_TEXT to " ",
                BLOCK_COMMENT to "{%{hidden}%}"
            ),
            tokenize("hello {{~ x ~}} {%{hidden}%}", ScribanLexerMode.TEXT).tokens
        )
    }

    @Test
    fun `html mode highlights tags attributes and embedded scripts`() {
        assertEquals(
            listOf(
                HOST_TAG to "<p", WHITESPACE to " ", HOST_ATTRIBUTE to "id", SYMBOL to "=",
                HOST_STRING to "'a'", HOST_TAG to ">", EMBED_START to "{{", WHITESPACE to " ",
                NUMBER to "1", WHITESPACE to " ", EMBED_END to "}}",
                HOST_TAG to "</p", HOST_TAG to ">"
            ),
            tokenize("<p id='a'>{{ 1 }}</p>", ScribanLexerMode.HTML).tokens
        )
    }

    @Test
    fun `csharp mode highlights keywords comments strings and embedded scripts`() {
        assertEquals(
            listOf(
                HOST_KEYWORD to "class", HOST_TEXT to " ", HOST_TEXT to "C", HOST_TEXT to " { ",
                HOST_COMMENT to "// c", HOST_TEXT to "\n ",
                EMBED_START to "{{", WHITESPACE to " ", NUMBER to "2", WHITESPACE to " ",
                EMBED_END to "}}", HOST_TEXT to " }"
            ),
            tokenize("class C { // c\n {{ 2 }} }", ScribanLexerMode.CSHARP).tokens
        )
    }

    @Test
    fun `lexer state restores string context`() {
        val first = tokenize("abc {{ 'x", ScribanLexerMode.TEXT)
        assertEquals(
            listOf(
                HOST_TEXT to "abc ", EMBED_START to "{{", WHITESPACE to " ",
                STRING to "'", STRING to "x"
            ),
            first.tokens
        )

        val second = tokenize("y' }} tail", ScribanLexerMode.TEXT, first.state)
        assertEquals(
            listOf(
                STRING to "y", STRING to "'", WHITESPACE to " ", EMBED_END to "}}",
                HOST_TEXT to " tail"
            ),
            second.tokens
        )
    }

    @Test
    fun `first token is available after start`() {
        val lexer = ScribanLexer(ScribanLexerMode.SCRIPT)
        lexer.start("x", 0, 1, 0)

        assertNotNull(lexer.tokenType)
        assertEquals(0, lexer.tokenStart)
        assertEquals(1, lexer.tokenEnd)
    }

    @Test
    fun `builtin functions are tokenized as builtins`() {
        val names = listOf(
            "array", "blank", "date", "empty", "html", "include", "include_join",
            "math", "object", "regex", "string", "timespan"
        )
        assertEquals(
            names.flatMap { listOf(BUILTIN_FUNCTION to it, WHITESPACE to " ") }.dropLast(1),
            tokenize(names.joinToString(" "), ScribanLexerMode.SCRIPT).tokens
        )
    }

    @Test
    fun `custom function definitions and calls are tokenized without validation`() {
        assertEquals(
            listOf(
                KEYWORD to "func", WHITESPACE to " ", FUNCTION_DECLARATION to "calculate_tax",
                LPAREN to "(", IDENTIFIER to "amount", SYMBOL to ",", WHITESPACE to " ",
                IDENTIFIER to "rate", WHITESPACE to " ", SYMBOL to "=", WHITESPACE to " ",
                NUMBER to "0.1", RPAREN to ")", WHITESPACE to " ", KEYWORD to "ret",
                WHITESPACE to " ", IDENTIFIER to "amount", WHITESPACE to " ", SYMBOL to "*",
                WHITESPACE to " ", IDENTIFIER to "rate", WHITESPACE to " ", KEYWORD to "end"
            ),
            tokenize("func calculate_tax(amount, rate = 0.1) ret amount * rate end", ScribanLexerMode.SCRIPT).tokens
        )

        assertEquals(
            listOf(
                IDENTIFIER to "amount", WHITESPACE to " ", SYMBOL to "|", WHITESPACE to " ",
                FUNCTION_CALL to "calculate_tax", WHITESPACE to " ", IDENTIFIER to "rate",
                SYMBOL to ":", NUMBER to "0.13", WHITESPACE to " ", SYMBOL to "|",
                WHITESPACE to " ", BUILTIN_FUNCTION to "math", SYMBOL to ".", IDENTIFIER to "round",
                WHITESPACE to " ", NUMBER to "2"
            ),
            tokenize("amount | calculate_tax rate:0.13 | math.round 2", ScribanLexerMode.SCRIPT).tokens
        )

        assertEquals(
            listOf(
                IDENTIFIER to "x", WHITESPACE to " ", SYMBOL to "|>", WHITESPACE to " ",
                FUNCTION_CALL to "my_func"
            ),
            tokenize("x |> my_func", ScribanLexerMode.SCRIPT).tokens
        )

        assertEquals(
            listOf(IDENTIFIER to "totally_unknown", WHITESPACE to " ", NUMBER to "1"),
            tokenize("totally_unknown 1", ScribanLexerMode.SCRIPT).tokens
        )
    }

    private data class LexResult(val tokens: List<Pair<IElementType, String>>, val state: Int)

    private fun tokenize(text: String, mode: ScribanLexerMode, initialState: Int = 0): LexResult {
        val lexer = ScribanLexer(mode)
        lexer.start(text, 0, text.length, initialState)
        val tokens = mutableListOf<Pair<IElementType, String>>()
        lexer.advance()
        while (lexer.tokenType != null) {
            tokens += lexer.tokenType!! to text.substring(lexer.tokenStart, lexer.tokenEnd)
            lexer.advance()
        }
        return LexResult(tokens, lexer.state)
    }
}
