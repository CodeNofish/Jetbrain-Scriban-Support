package cool.nofish.scriban.editor

import com.intellij.codeInsight.editorActions.TypedHandlerDelegate
import com.intellij.codeInsight.editorActions.TypedHandlerDelegate.Result
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.fileTypes.FileType
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiFile
import cool.nofish.scriban.ScribanLanguage

class ScribanTypedHandlerDelegate : TypedHandlerDelegate() {
    override fun beforeCharTyped(
        c: Char,
        project: Project,
        editor: Editor,
        file: PsiFile,
        fileType: FileType
    ): Result {
        if (file.language != ScribanLanguage.INSTANCE) return Result.CONTINUE

        val closing = ScribanLanguageConfiguration.autoClose(c) ?: return Result.CONTINUE
        val caret = editor.caretModel.primaryCaret
        val document = editor.document

        if (caret.hasSelection()) {
            val start = caret.selectionStart
            val end = caret.selectionEnd
            val selected = document.getText(TextRange(start, end))
            WriteCommandAction.runWriteCommandAction(project) {
                document.replaceString(start, end, "$c$selected$closing")
                caret.setSelection(start + 1, start + 1 + selected.length)
            }
            return Result.STOP
        }

        val offset = caret.offset
        if (offset < document.textLength) {
            val nextChar = document.getText(TextRange(offset, offset + 1))
            if (nextChar == closing.toString() || nextChar[0].isLetterOrDigit()) return Result.CONTINUE
        }

        WriteCommandAction.runWriteCommandAction(project) {
            document.insertString(offset, closing.toString())
        }
        return Result.CONTINUE
    }

    override fun charTyped(c: Char, project: Project, editor: Editor, file: PsiFile): Result {
        if (file.language != ScribanLanguage.INSTANCE) return Result.CONTINUE

        val closing = ScribanLanguageConfiguration.autoClose(c) ?: return Result.CONTINUE
        val caret = editor.caretModel.primaryCaret
        val document = editor.document
        val offset = caret.offset
        if (offset < document.textLength && document.getText(TextRange(offset, offset + 1)) == closing.toString()) {
            caret.moveToOffset(offset + 1)
        }
        return Result.CONTINUE
    }
}
