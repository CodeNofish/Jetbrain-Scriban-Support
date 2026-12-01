package cool.nofish.scriban.highlighting

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.psi.tree.IElementType
import cool.nofish.scriban.lexer.ScribanLexer
import cool.nofish.scriban.lexer.ScribanLexerMode
import cool.nofish.scriban.lexer.ScribanTokenTypes

class ScribanSyntaxHighlighter(
    private val mode: ScribanLexerMode = ScribanLexerMode.SCRIPT
) : SyntaxHighlighterBase() {

    override fun getHighlightingLexer(): Lexer = ScribanLexer(mode)

    override fun getTokenHighlights(tokenType: IElementType?): Array<TextAttributesKey> = pack(KEYS[tokenType])

    companion object {
        val BAD_CHARACTER: TextAttributesKey = TextAttributesKey.createTextAttributesKey(
            "SCRIBAN_BAD_CHARACTER",
            DefaultLanguageHighlighterColors.INVALID_STRING_ESCAPE
        )

        val EMBED_DELIMITER: TextAttributesKey = TextAttributesKey.createTextAttributesKey(
            "SCRIBAN_EMBED_DELIMITER",
            DefaultLanguageHighlighterColors.BRACES
        )

        private val KEYS: Map<IElementType, TextAttributesKey> = mapOf(
            ScribanTokenTypes.WHITESPACE to DefaultLanguageHighlighterColors.IDENTIFIER,
            ScribanTokenTypes.LINE_COMMENT to DefaultLanguageHighlighterColors.LINE_COMMENT,
            ScribanTokenTypes.BLOCK_COMMENT to DefaultLanguageHighlighterColors.BLOCK_COMMENT,
            ScribanTokenTypes.KEYWORD to DefaultLanguageHighlighterColors.KEYWORD,
            ScribanTokenTypes.BUILTIN_FUNCTION to DefaultLanguageHighlighterColors.FUNCTION_CALL,
            ScribanTokenTypes.FUNCTION_DECLARATION to DefaultLanguageHighlighterColors.FUNCTION_DECLARATION,
            ScribanTokenTypes.FUNCTION_CALL to DefaultLanguageHighlighterColors.FUNCTION_CALL,
            ScribanTokenTypes.BOOLEAN to DefaultLanguageHighlighterColors.KEYWORD,
            ScribanTokenTypes.NUMBER to DefaultLanguageHighlighterColors.NUMBER,
            ScribanTokenTypes.STRING to DefaultLanguageHighlighterColors.STRING,
            ScribanTokenTypes.ESCAPE to DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE,
            ScribanTokenTypes.EMBED_START to EMBED_DELIMITER,
            ScribanTokenTypes.EMBED_END to EMBED_DELIMITER,
            ScribanTokenTypes.LPAREN to DefaultLanguageHighlighterColors.PARENTHESES,
            ScribanTokenTypes.RPAREN to DefaultLanguageHighlighterColors.PARENTHESES,
            ScribanTokenTypes.LBRACKET to DefaultLanguageHighlighterColors.BRACKETS,
            ScribanTokenTypes.RBRACKET to DefaultLanguageHighlighterColors.BRACKETS,
            ScribanTokenTypes.LBRACE to DefaultLanguageHighlighterColors.BRACES,
            ScribanTokenTypes.RBRACE to DefaultLanguageHighlighterColors.BRACES,
            ScribanTokenTypes.HOST_TAG to DefaultLanguageHighlighterColors.MARKUP_TAG,
            ScribanTokenTypes.HOST_ATTRIBUTE to DefaultLanguageHighlighterColors.MARKUP_ATTRIBUTE,
            ScribanTokenTypes.HOST_STRING to DefaultLanguageHighlighterColors.STRING,
            ScribanTokenTypes.HOST_COMMENT to DefaultLanguageHighlighterColors.LINE_COMMENT,
            ScribanTokenTypes.HOST_KEYWORD to DefaultLanguageHighlighterColors.KEYWORD,
            ScribanTokenTypes.BAD_CHARACTER to BAD_CHARACTER
        )
    }
}
