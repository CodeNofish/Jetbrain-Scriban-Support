package cool.nofish.scriban.editor

import com.intellij.codeInsight.editorActions.enter.EnterHandlerDelegateAdapter
import com.intellij.codeInsight.editorActions.enter.EnterHandlerDelegate.Result
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiFile
import cool.nofish.scriban.ScribanLanguage

class ScribanEnterHandlerDelegate : EnterHandlerDelegateAdapter() {
    override fun postProcessEnter(file: PsiFile, editor: Editor, dataContext: DataContext): Result {
        if (file.language != ScribanLanguage.INSTANCE) return Result.Continue

        val document = editor.document
        val caret = editor.caretModel.primaryCaret
        val line = document.getLineNumber(caret.offset)
        if (line <= 0) return Result.Continue

        val previousLine = document.getText(
            TextRange(document.getLineStartOffset(line - 1), document.getLineEndOffset(line - 1))
        )
        val currentLineStart = document.getLineStartOffset(line)
        val currentLine = document.getText(TextRange(currentLineStart, document.getLineEndOffset(line)))
        val currentIndent = ScribanLanguageConfiguration.leadingWhitespace(currentLine)
        val targetIndent = ScribanLanguageConfiguration.nextIndent(previousLine, currentIndent)
        if (targetIndent == currentIndent) return Result.Continue

        val delta = targetIndent.length - currentIndent.length
        WriteCommandAction.runWriteCommandAction(file.project) {
            document.replaceString(currentLineStart, currentLineStart + currentIndent.length, targetIndent)
            caret.moveToOffset(caret.offset + delta)
        }
        return Result.Continue
    }
}
