package cool.nofish.scriban

import com.intellij.lang.Language
import com.intellij.openapi.fileTypes.FileType
import com.intellij.openapi.fileTypes.LanguageFileType
import com.intellij.openapi.util.IconLoader
import com.intellij.openapi.vfs.VirtualFile
import cool.nofish.scriban.lexer.ScribanLexerMode
import javax.swing.Icon

internal val SCRIBAN_ICON = IconLoader.getIcon("/icons/scriban.svg", ScribanFileType::class.java)

interface ScribanModeFileType {
    val lexerMode: ScribanLexerMode
}

class ScribanFileType : LanguageFileType(ScribanLanguage.INSTANCE), ScribanModeFileType {
    override val lexerMode = ScribanLexerMode.SCRIPT

    override fun getName(): String = "Scriban"
    override fun getDisplayName(): String = "Scriban"
    override fun getDescription(): String = "Scriban script"
    override fun getDefaultExtension(): String = "scriban"
    override fun getIcon(): Icon = SCRIBAN_ICON

    companion object {
        @JvmField
        val INSTANCE = ScribanFileType()
    }
}

class ScribanTextFileType : LanguageFileType(ScribanLanguage.INSTANCE), ScribanModeFileType {
    override val lexerMode = ScribanLexerMode.TEXT

    override fun getName(): String = "Scriban Text"
    override fun getDisplayName(): String = "Scriban Text"
    override fun getDescription(): String = "Scriban text template"
    override fun getDefaultExtension(): String = "scriban-txt"
    override fun getIcon(): Icon = SCRIBAN_ICON

    companion object {
        @JvmField
        val INSTANCE = ScribanTextFileType()
    }
}

class ScribanHtmlFileType : LanguageFileType(ScribanLanguage.INSTANCE), ScribanModeFileType {
    override val lexerMode = ScribanLexerMode.HTML

    override fun getName(): String = "Scriban HTML"
    override fun getDisplayName(): String = "Scriban HTML"
    override fun getDescription(): String = "Scriban HTML template"
    override fun getDefaultExtension(): String = "scriban-html"
    override fun getIcon(): Icon = SCRIBAN_ICON

    companion object {
        @JvmField
        val INSTANCE = ScribanHtmlFileType()
    }
}

class ScribanCSharpFileType : LanguageFileType(ScribanLanguage.INSTANCE), ScribanModeFileType {
    override val lexerMode = ScribanLexerMode.CSHARP

    override fun getName(): String = "Scriban CSharp"
    override fun getDisplayName(): String = "Scriban C#"
    override fun getDescription(): String = "Scriban C# template"
    override fun getDefaultExtension(): String = "scriban-cs"
    override fun getIcon(): Icon = SCRIBAN_ICON

    companion object {
        @JvmField
        val INSTANCE = ScribanCSharpFileType()
    }
}

object ScribanFileTypes {
    val ALL: List<LanguageFileType> = listOf(
        ScribanFileType.INSTANCE,
        ScribanTextFileType.INSTANCE,
        ScribanHtmlFileType.INSTANCE,
        ScribanCSharpFileType.INSTANCE
    )

    private val byExtension: Map<String, LanguageFileType> = buildMap {
        fun register(fileType: LanguageFileType, vararg extensions: String) {
            extensions.forEach { put(it.lowercase(), fileType) }
        }

        register(
            ScribanFileType.INSTANCE,
            "scriban", "sbn"
        )
        register(
            ScribanTextFileType.INSTANCE,
            "scriban-txt", "sbn-txt", "sbntxt"
        )
        register(
            ScribanHtmlFileType.INSTANCE,
            "scriban-html", "scriban-htm", "sbn-html", "sbn-htm", "sbnhtml", "sbnhtm"
        )
        register(
            ScribanCSharpFileType.INSTANCE,
            "scriban-cs", "sbn-cs", "sbncs"
        )
    }

    val extensions: Set<String> get() = byExtension.keys

    fun forExtension(extension: String): LanguageFileType? =
        byExtension[extension.removePrefix(".").lowercase()]

    fun forFile(file: VirtualFile?): LanguageFileType? =
        file?.fileType?.takeIf { it in ALL } as? LanguageFileType

    fun lexerMode(fileType: FileType?): ScribanLexerMode =
        (fileType as? ScribanModeFileType)?.lexerMode ?: ScribanLexerMode.SCRIPT

    fun language(): Language = ScribanLanguage.INSTANCE
}
