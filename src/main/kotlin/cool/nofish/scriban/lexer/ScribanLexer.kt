package cool.nofish.scriban.lexer

import com.intellij.lexer.LexerBase
import com.intellij.psi.tree.IElementType
import cool.nofish.scriban.lexer.ScribanTokenTypes.BAD_CHARACTER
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

class ScribanLexer(private val mode: ScribanLexerMode = ScribanLexerMode.SCRIPT) : LexerBase() {
    private var myBuffer: CharSequence = ""
    private var myBufferEnd = 0
    private var myPosition = 0
    private var myTokenStart = 0
    private var myTokenEnd = 0
    private var myTokenType: IElementType? = null
    private var tokenLocationPending = false

    private var state = STATE_HOST
    private var stringQuote = '\''
    private var stringReturnState = STATE_SCRIPT
    private var nameContext = NAME_NONE

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        myBuffer = buffer
        myBufferEnd = endOffset.coerceIn(startOffset, buffer.length)
        myPosition = startOffset
        myTokenStart = startOffset
        myTokenEnd = startOffset
        myTokenType = null

        if (initialState == 0) {
            state = if (mode == ScribanLexerMode.SCRIPT) STATE_SCRIPT else STATE_HOST
            stringQuote = '\''
            stringReturnState = STATE_SCRIPT
            nameContext = NAME_NONE
        } else {
            state = initialState and 0xFF
            stringQuote = ((initialState shr 8) and 0xFF).toChar()
            stringReturnState = (initialState shr 16) and 0xFF
            nameContext = (initialState shr 24) and 0xFF
        }
        tokenLocationPending = true
    }

    override fun advance() {
        tokenLocationPending = false
        myTokenStart = myPosition
        if (myTokenStart >= myBufferEnd) {
            myTokenEnd = myTokenStart
            myTokenType = null
            return
        }

        when (state) {
            STATE_STRING -> lexString()
            STATE_SCRIPT -> lexScript()
            STATE_HOST_TAG -> lexHostTag()
            else -> lexHost()
        }
        myPosition = myTokenEnd
    }

    override fun getState(): Int {
        locateToken()
        return state or (stringQuote.code shl 8) or (stringReturnState shl 16) or (nameContext shl 24)
    }

    override fun getTokenType(): IElementType? {
        locateToken()
        return myTokenType
    }

    override fun getTokenStart(): Int {
        locateToken()
        return myTokenStart
    }

    override fun getTokenEnd(): Int {
        locateToken()
        return myTokenEnd
    }

    private fun locateToken() {
        if (tokenLocationPending) advance()
    }

    override fun getBufferSequence(): CharSequence = myBuffer

    override fun getBufferEnd(): Int = myBufferEnd

    private fun lexScript() {
        val c = currentChar()
        when {
            mode != ScribanLexerMode.SCRIPT &&
                (startsWith("}}") || startsWith("~}}") || startsWith("-}}")) -> {
                setToken(EMBED_END, embedEndLength())
                state = STATE_HOST
            }

            c.isWhitespace() -> setToken(WHITESPACE, runWhile(Char::isWhitespace))

            c == '#' -> lexScribanComment()

            c == '\'' || c == '"' || c == '`' -> {
                stringQuote = c
                stringReturnState = STATE_SCRIPT
                state = STATE_STRING
                setToken(STRING, 1)
            }

            c.isDigit() || (c == '.' && peek(myTokenStart + 1).isDigit()) -> setToken(NUMBER, scanNumber())

            c.isLetter() || c == '_' -> {
                val length = runWhile { it.isLetterOrDigit() || it == '_' }
                val word = myBuffer.substring(myTokenStart, myTokenStart + length)
                val tokenType = when {
                    word == "true" || word == "false" -> BOOLEAN
                    word in BUILTIN_FUNCTIONS -> BUILTIN_FUNCTION
                    nameContext == NAME_DECLARATION -> FUNCTION_DECLARATION
                    nameContext == NAME_CALL -> FUNCTION_CALL
                    word in SCRIBAN_KEYWORDS -> KEYWORD
                    else -> IDENTIFIER
                }
                setToken(tokenType, length)
                if (word == "func") nameContext = NAME_DECLARATION
            }

            c == '(' -> setToken(LPAREN, 1)
            c == ')' -> setToken(RPAREN, 1)
            c == '[' -> setToken(LBRACKET, 1)
            c == ']' -> setToken(RBRACKET, 1)
            c == '{' -> setToken(LBRACE, 1)
            c == '}' -> setToken(RBRACE, 1)
            c == '|' && peek(myTokenStart + 1) == '>' -> {
                setToken(SYMBOL, 2)
                nameContext = NAME_CALL
            }
            c == '|' -> {
                setToken(SYMBOL, 1)
                nameContext = NAME_CALL
            }
            c == '@' -> {
                setToken(SYMBOL, 1)
                nameContext = NAME_CALL
            }
            c == '^' -> {
                setToken(SYMBOL, if (peek(myTokenStart + 1) == '^') 2 else 1)
                nameContext = NAME_CALL
            }
            c == '\u0000' -> setToken(BAD_CHARACTER, 1)
            else -> setToken(SYMBOL, 1)
        }
    }

    private fun lexString() {
        val c = currentChar()
        when {
            c == '`' && stringQuote == '`' && peek(myTokenStart + 1) == '`' ->
                setToken(ESCAPE, minOf(2, myBufferEnd - myTokenStart))
            c == '\\' && stringQuote != '`' -> setToken(ESCAPE, minOf(2, myBufferEnd - myTokenStart))
            c == stringQuote -> {
                setToken(STRING, 1)
                state = stringReturnState
            }

            else -> {
                var i = myTokenStart + 1
                while (i < myBufferEnd) {
                    val ch = myBuffer[i]
                    if (ch == stringQuote ||
                        (ch == '\\' && stringQuote != '`') ||
                        (ch == '`' && stringQuote == '`')
                    ) break
                    i++
                }
                setToken(STRING, i - myTokenStart)
            }
        }
    }

    private fun lexScribanComment() {
        if (peek(myTokenStart + 1) == '#') {
            var hashCount = 2
            while (peek(myTokenStart + hashCount) == '#') hashCount++
            var i = myTokenStart + hashCount
            while (i < myBufferEnd) {
                if (peek(i) == '#' && hashCountAt(i) >= hashCount) {
                    i += hashCount
                    break
                }
                if (mode != ScribanLexerMode.SCRIPT && startsWith(i, "}}")) break
                i++
            }
            setToken(BLOCK_COMMENT, i - myTokenStart)
        } else {
            var i = myTokenStart + 1
            while (i < myBufferEnd && myBuffer[i] != '\n' && myBuffer[i] != '\r') {
                if (mode != ScribanLexerMode.SCRIPT && startsWith(i, "}}")) break
                i++
            }
            setToken(LINE_COMMENT, i - myTokenStart)
        }
    }

    private fun lexHost() {
        val c = currentChar()
        when {
            mode == ScribanLexerMode.SCRIPT -> {
                state = STATE_SCRIPT
                lexScript()
            }

            startsWith("{%{") || startsWith("{%{~") || startsWith("{%{-") -> lexTemplateComment()

            startsWith("{{~") || startsWith("{{-") -> {
                setToken(EMBED_START, 3)
                state = STATE_SCRIPT
            }

            startsWith("{{") -> {
                setToken(EMBED_START, 2)
                state = STATE_SCRIPT
            }

            mode == ScribanLexerMode.HTML -> lexHtmlHost(c)
            mode == ScribanLexerMode.CSHARP -> lexCSharpHost(c)
            else -> setToken(HOST_TEXT, runUntilEmbeddedStart())
        }
    }

    private fun lexTemplateComment() {
        var i = myTokenStart + 3
        if (peek(i) == '~' || peek(i) == '-') i++
        while (i < myBufferEnd &&
            !startsWith(i, "}%}") && !startsWith(i, "~}%}") && !startsWith(i, "-}%}")
        ) i++
        when {
            startsWith(i, "~}%}") || startsWith(i, "-}%}") -> i += 4
            startsWith(i, "}%}") -> i += 3
        }
        setToken(BLOCK_COMMENT, i - myTokenStart)
    }

    private fun lexHtmlHost(c: Char) {
        when {
            startsWith("<!--") -> {
                var i = myTokenStart + 4
                while (i < myBufferEnd && !startsWith(i, "-->")) i++
                if (startsWith(i, "-->")) i += 3
                setToken(HOST_COMMENT, i - myTokenStart)
            }

            c == '<' && (peek(myTokenStart + 1).isLetter() || peek(myTokenStart + 1) == '/') -> {
                var i = myTokenStart + 1
                if (peek(i) == '/') i++
                while (i < myBufferEnd && (peek(i).isLetterOrDigit() || peek(i) == '-' || peek(i) == ':')) i++
                setToken(HOST_TAG, i - myTokenStart)
                state = STATE_HOST_TAG
            }

            else -> setToken(HOST_TEXT, runUntilHtmlSpecial())
        }
    }

    private fun lexHostTag() {
        val c = currentChar()
        when {
            c == '>' || c == '/' -> {
                setToken(HOST_TAG, 1)
                if (c == '>') state = STATE_HOST
            }

            c.isWhitespace() -> setToken(WHITESPACE, runWhile(Char::isWhitespace))
            c == '"' || c == '\'' -> {
                val quote = c
                var i = myTokenStart + 1
                while (i < myBufferEnd && peek(i) != quote) i++
                if (i < myBufferEnd) i++
                setToken(HOST_STRING, i - myTokenStart)
            }

            c.isLetter() || c == '_' || c == ':' -> setToken(HOST_ATTRIBUTE, runWhile {
                it.isLetterOrDigit() || it == '_' || it == '-' || it == ':'
            })

            else -> setToken(SYMBOL, 1)
        }
    }

    private fun lexCSharpHost(c: Char) {
        when {
            startsWith("//") -> {
                var i = myTokenStart + 2
                while (i < myBufferEnd && myBuffer[i] != '\n' && myBuffer[i] != '\r') i++
                setToken(HOST_COMMENT, i - myTokenStart)
            }

            startsWith("/*") -> {
                var i = myTokenStart + 2
                while (i < myBufferEnd && !startsWith(i, "*/")) i++
                if (startsWith(i, "*/")) i += 2
                setToken(HOST_COMMENT, i - myTokenStart)
            }

            c == '"' || c == '\'' -> {
                val quote = c
                var i = myTokenStart + 1
                while (i < myBufferEnd && peek(i) != quote) {
                    i += if (peek(i) == '\\') 2 else 1
                }
                if (i < myBufferEnd) i++
                setToken(HOST_STRING, i - myTokenStart)
            }

            c.isLetter() || c == '_' -> {
                val length = runWhile { it.isLetterOrDigit() || it == '_' }
                val word = myBuffer.substring(myTokenStart, myTokenStart + length)
                setToken(if (word in CSHARP_KEYWORDS) HOST_KEYWORD else HOST_TEXT, length)
            }

            else -> setToken(HOST_TEXT, runUntilCSharpSpecial())
        }
    }

    private fun scanNumber(): Int {
        var i = myTokenStart
        if (peek(i) == '.') i++
        while (peek(i).isDigit()) i++
        if (peek(i) == '.' && peek(i + 1).isDigit()) {
            i++
            while (peek(i).isDigit()) i++
        }
        if (peek(i) == 'e' || peek(i) == 'E') {
            val exponentStart = i
            i++
            if (peek(i) == '+' || peek(i) == '-') i++
            if (peek(i).isDigit()) {
                while (peek(i).isDigit()) i++
            } else {
                i = exponentStart
            }
        }
        return i - myTokenStart
    }

    private fun runUntilEmbeddedStart(): Int {
        var i = myTokenStart + 1
        while (i < myBufferEnd && !startsWith(i, "{{") && !startsWith(i, "{%{")) i++
        return i - myTokenStart
    }

    private fun runUntilHtmlSpecial(): Int {
        var i = myTokenStart + 1
        while (i < myBufferEnd && myBuffer[i] != '<' && !startsWith(i, "{{") && !startsWith(i, "{%{")) i++
        return i - myTokenStart
    }

    private fun runUntilCSharpSpecial(): Int {
        var i = myTokenStart + 1
        while (i < myBufferEnd) {
            val ch = myBuffer[i]
            if (ch.isLetter() || ch == '_' || ch == '/' || ch == '"' || ch == '\'' ||
                startsWith(i, "{{") || startsWith(i, "{%{")
            ) break
            i++
        }
        return i - myTokenStart
    }

    private fun runWhile(predicate: (Char) -> Boolean): Int {
        var i = myTokenStart + 1
        while (i < myBufferEnd && predicate(myBuffer[i])) i++
        return i - myTokenStart
    }

    private fun embedEndLength(): Int = when {
        startsWith("~}}") || startsWith("-}}") -> 3
        else -> 2
    }

    private fun currentChar(): Char = myBuffer[myTokenStart]

    private fun peek(offset: Int): Char = if (offset in myTokenStart until myBufferEnd) myBuffer[offset] else '\u0000'

    private fun startsWith(literal: String): Boolean = startsWith(myTokenStart, literal)

    private fun startsWith(offset: Int, literal: String): Boolean {
        if (offset + literal.length > myBufferEnd) return false
        for (i in literal.indices) {
            if (myBuffer[offset + i] != literal[i]) return false
        }
        return true
    }

    private fun hashCountAt(offset: Int): Int {
        var count = 0
        while (peek(offset + count) == '#') count++
        return count
    }

    private fun setToken(type: IElementType, length: Int) {
        myTokenType = type
        myTokenEnd = minOf(myBufferEnd, myTokenStart + maxOf(1, length))
        if (type != WHITESPACE && type != LINE_COMMENT && type != BLOCK_COMMENT) {
            nameContext = NAME_NONE
        }
    }

    companion object {
        private const val STATE_HOST = 0
        private const val STATE_SCRIPT = 1
        private const val STATE_STRING = 2
        private const val STATE_HOST_TAG = 3

        private const val NAME_NONE = 0
        private const val NAME_DECLARATION = 1
        private const val NAME_CALL = 2

        private val SCRIBAN_KEYWORDS = setOf(
            "func", "do", "end", "if", "else", "for", "break", "continue", "in", "while",
            "capture", "readonly", "import", "with", "wrap", "ret", "case",
            "when", "this", "tablerow"
        )

        private val BUILTIN_FUNCTIONS = setOf(
            "array", "blank", "date", "empty", "html", "include", "include_join",
            "math", "object", "regex", "string", "timespan"
        )

        private val CSHARP_KEYWORDS = setOf(
            "namespace", "using", "class", "struct", "interface", "enum", "case", "else",
            "if", "default", "break", "continue", "return", "throw", "yield", "goto", "do",
            "for", "foreach", "in", "while", "switch", "catch", "try", "finally", "when",
            "add", "alias", "as", "await", "base", "checked", "delegate", "event", "explicit",
            "extern", "get", "implicit", "is", "lock", "nameof", "new", "remove", "set",
            "static", "this", "typeof", "unchecked", "var", "where", "public", "private",
            "protected", "internal", "void", "string", "int", "bool", "true", "false"
        )
    }
}
