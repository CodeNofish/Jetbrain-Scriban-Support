package cool.nofish.scriban.lexer

import com.intellij.psi.tree.IElementType
import cool.nofish.scriban.ScribanLanguage

object ScribanTokenTypes {
    private fun token(name: String): IElementType = IElementType(name, ScribanLanguage.INSTANCE)

    val WHITESPACE = token("SCRIBAN_WHITESPACE")
    val LINE_COMMENT = token("SCRIBAN_LINE_COMMENT")
    val BLOCK_COMMENT = token("SCRIBAN_BLOCK_COMMENT")
    val KEYWORD = token("SCRIBAN_KEYWORD")
    val BUILTIN_FUNCTION = token("SCRIBAN_BUILTIN_FUNCTION")
    val FUNCTION_DECLARATION = token("SCRIBAN_FUNCTION_DECLARATION")
    val FUNCTION_CALL = token("SCRIBAN_FUNCTION_CALL")
    val BOOLEAN = token("SCRIBAN_BOOLEAN")
    val NUMBER = token("SCRIBAN_NUMBER")
    val STRING = token("SCRIBAN_STRING")
    val ESCAPE = token("SCRIBAN_ESCAPE")
    val EMBED_START = token("SCRIBAN_EMBED_START")
    val EMBED_END = token("SCRIBAN_EMBED_END")
    val IDENTIFIER = token("SCRIBAN_IDENTIFIER")
    val SYMBOL = token("SCRIBAN_SYMBOL")
    val LPAREN = token("SCRIBAN_LPAREN")
    val RPAREN = token("SCRIBAN_RPAREN")
    val LBRACKET = token("SCRIBAN_LBRACKET")
    val RBRACKET = token("SCRIBAN_RBRACKET")
    val LBRACE = token("SCRIBAN_LBRACE")
    val RBRACE = token("SCRIBAN_RBRACE")
    val HOST_TEXT = token("SCRIBAN_HOST_TEXT")
    val HOST_TAG = token("SCRIBAN_HOST_TAG")
    val HOST_ATTRIBUTE = token("SCRIBAN_HOST_ATTRIBUTE")
    val HOST_STRING = token("SCRIBAN_HOST_STRING")
    val HOST_COMMENT = token("SCRIBAN_HOST_COMMENT")
    val HOST_KEYWORD = token("SCRIBAN_HOST_KEYWORD")
    val BAD_CHARACTER = token("SCRIBAN_BAD_CHARACTER")
}
