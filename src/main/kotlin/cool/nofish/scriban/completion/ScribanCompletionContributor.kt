package cool.nofish.scriban.completion

import com.intellij.codeInsight.completion.CompletionContributor
import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.completion.CompletionResultSet
import com.intellij.codeInsight.lookup.LookupElement
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.openapi.util.TextRange
import cool.nofish.scriban.SCRIBAN_ICON
import cool.nofish.scriban.ScribanFileTypes

class ScribanCompletionContributor : CompletionContributor() {
    override fun fillCompletionVariants(parameters: CompletionParameters, result: CompletionResultSet) {
        if (parameters.originalFile.fileType !in ScribanFileTypes.ALL) return

        val document = parameters.editor.document
        val offset = minOf(parameters.offset, document.textLength)
        val textBeforeCaret = document.getText(TextRange(0, offset))
        val namespace = NAMESPACE_BEFORE_CARET.find(textBeforeCaret)?.groupValues?.get(1)

        val elements = if (namespace != null) {
            val members = ScribanBuiltins.MEMBERS[namespace]
            if (members != null) {
                members.map { toLookupElement(it, "$namespace.*") }
            } else {
                ScribanBuiltins.MEMBERS.values.flatten()
                    .distinctBy { it.name }
                    .map { toLookupElement(it, "内置成员") }
            }
        } else {
            (ScribanBuiltins.ROOT_OBJECTS + ScribanBuiltins.LIQUID_ALIASES)
                .distinctBy { it.name }
                .map { toLookupElement(it, it.group) }
        }

        result.addAllElements(elements)
    }

    private fun toLookupElement(hint: ScribanFunctionHint, typeText: String): LookupElement =
        LookupElementBuilder.create(hint.name)
            .withPresentableText(hint.name)
            .withIcon(SCRIBAN_ICON)
            .withBoldness(true)
            .withTailText("  ${hint.description}", true)
            .withTypeText(typeText, true)

    companion object {
        private val NAMESPACE_BEFORE_CARET =
            Regex("""([A-Za-z_][A-Za-z0-9_]*)\s*\.\s*[A-Za-z0-9_]*$""")
    }
}
