package cool.nofish.scriban.editor

import com.intellij.lang.BracePair
import com.intellij.lang.PairedBraceMatcher
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IElementType
import cool.nofish.scriban.lexer.ScribanTokenTypes

class ScribanPairedBraceMatcher : PairedBraceMatcher {
    override fun getPairs(): Array<BracePair> = arrayOf(
        BracePair(ScribanTokenTypes.LPAREN, ScribanTokenTypes.RPAREN, false),
        BracePair(ScribanTokenTypes.LBRACKET, ScribanTokenTypes.RBRACKET, false),
        BracePair(ScribanTokenTypes.LBRACE, ScribanTokenTypes.RBRACE, true)
    )

    override fun getCodeConstructStart(file: PsiFile?, openingBraceOffset: Int): Int = openingBraceOffset

    override fun isPairedBracesAllowedBeforeType(lbraceType: IElementType, contextType: IElementType?): Boolean = true
}
