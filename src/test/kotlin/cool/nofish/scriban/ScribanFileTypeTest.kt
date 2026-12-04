package cool.nofish.scriban

import cool.nofish.scriban.lexer.ScribanLexerMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScribanFileTypeTest {
    @Test
    fun `registers every extension from vscode plugin`() {
        val expected = mapOf(
            "scriban" to ScribanFileType.INSTANCE,
            "sbn" to ScribanFileType.INSTANCE,
            "scriban-txt" to ScribanTextFileType.INSTANCE,
            "sbn-txt" to ScribanTextFileType.INSTANCE,
            "sbntxt" to ScribanTextFileType.INSTANCE,
            "scriban-html" to ScribanHtmlFileType.INSTANCE,
            "scriban-htm" to ScribanHtmlFileType.INSTANCE,
            "sbn-html" to ScribanHtmlFileType.INSTANCE,
            "sbn-htm" to ScribanHtmlFileType.INSTANCE,
            "sbnhtml" to ScribanHtmlFileType.INSTANCE,
            "sbnhtm" to ScribanHtmlFileType.INSTANCE,
            "scriban-cs" to ScribanCSharpFileType.INSTANCE,
            "sbn-cs" to ScribanCSharpFileType.INSTANCE,
            "sbncs" to ScribanCSharpFileType.INSTANCE
        )

        expected.forEach { (extension, fileType) ->
            assertEquals(extension, fileType, ScribanFileTypes.forExtension(extension))
            assertEquals(".$extension", fileType, ScribanFileTypes.forExtension(".$extension"))
            assertEquals(extension.uppercase(), fileType, ScribanFileTypes.forExtension(extension.uppercase()))
        }
        assertEquals(expected.size, ScribanFileTypes.extensions.size)
        assertNull(ScribanFileTypes.forExtension("txt"))
    }

    @Test
    fun `maps file types to lexer modes`() {
        assertEquals(ScribanLexerMode.SCRIPT, ScribanFileTypes.lexerMode(ScribanFileType.INSTANCE))
        assertEquals(ScribanLexerMode.TEXT, ScribanFileTypes.lexerMode(ScribanTextFileType.INSTANCE))
        assertEquals(ScribanLexerMode.HTML, ScribanFileTypes.lexerMode(ScribanHtmlFileType.INSTANCE))
        assertEquals(ScribanLexerMode.CSHARP, ScribanFileTypes.lexerMode(ScribanCSharpFileType.INSTANCE))
        assertEquals(ScribanLexerMode.SCRIPT, ScribanFileTypes.lexerMode(null))
    }

    @Test
    fun `all file types share the scriban language`() {
        ScribanFileTypes.ALL.forEach { fileType ->
            assertEquals(ScribanLanguage.INSTANCE, fileType.language)
        }
    }

    @Test
    fun `file types have unique display names`() {
        assertEquals(
            listOf("Scriban", "Scriban Text", "Scriban HTML", "Scriban C#"),
            ScribanFileTypes.ALL.map { it.displayName }
        )
        assertEquals(
            ScribanFileTypes.ALL.size,
            ScribanFileTypes.ALL.map { it.displayName }.toSet().size
        )
    }
}
