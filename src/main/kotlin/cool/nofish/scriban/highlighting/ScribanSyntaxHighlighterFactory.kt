package cool.nofish.scriban.highlighting

import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import cool.nofish.scriban.ScribanFileTypes

class ScribanSyntaxHighlighterFactory : SyntaxHighlighterFactory() {
    override fun getSyntaxHighlighter(project: Project?, virtualFile: VirtualFile?): SyntaxHighlighter =
        ScribanSyntaxHighlighter(ScribanFileTypes.lexerMode(virtualFile?.fileType))
}
