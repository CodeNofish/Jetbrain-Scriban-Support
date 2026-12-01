package cool.nofish.scriban.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScribanLanguageConfigurationTest {
    @Test
    fun `bracket pairs match vscode configuration`() {
        assertEquals(listOf('(' to ')', '[' to ']', '{' to '}'), ScribanLanguageConfiguration.bracketPairs)
        assertEquals(')', ScribanLanguageConfiguration.autoClose('('))
        assertEquals(']', ScribanLanguageConfiguration.autoClose('['))
        assertEquals('}', ScribanLanguageConfiguration.autoClose('{'))
        assertEquals('"', ScribanLanguageConfiguration.autoClose('"'))
        assertEquals('\'', ScribanLanguageConfiguration.autoClose('\''))
        assertEquals('`', ScribanLanguageConfiguration.autoClose('`'))
        assertNull(ScribanLanguageConfiguration.autoClose('a'))
        assertEquals('"', ScribanLanguageConfiguration.surround('"'))
    }

    @Test
    fun `comment prefixes match vscode configuration`() {
        assertEquals("#", ScribanLanguageConfiguration.LINE_COMMENT_PREFIX)
        assertEquals("{%{", ScribanLanguageConfiguration.BLOCK_COMMENT_PREFIX)
        assertEquals("}%}", ScribanLanguageConfiguration.BLOCK_COMMENT_SUFFIX)
    }

    @Test
    fun `indent rules match vscode patterns`() {
        assertTrue(ScribanLanguageConfiguration.shouldIncreaseIndent("if x"))
        assertTrue(ScribanLanguageConfiguration.shouldIncreaseIndent("  else if y"))
        assertTrue(ScribanLanguageConfiguration.shouldIncreaseIndent("\tfor i in 1..3"))
        assertFalse(ScribanLanguageConfiguration.shouldIncreaseIndent("class X"))
        assertFalse(ScribanLanguageConfiguration.shouldIncreaseIndent("end"))

        assertTrue(ScribanLanguageConfiguration.shouldDecreaseIndent("end"))
        assertTrue(ScribanLanguageConfiguration.shouldDecreaseIndent("else"))
        assertTrue(ScribanLanguageConfiguration.shouldDecreaseIndent("case 1"))
        assertFalse(ScribanLanguageConfiguration.shouldDecreaseIndent("end; foo"))
    }

    @Test
    fun `computes next line indentation`() {
        assertEquals("        ", ScribanLanguageConfiguration.nextIndent("if x", "    "))
        assertEquals("    ", ScribanLanguageConfiguration.nextIndent("end", "        "))
        assertEquals("            ", ScribanLanguageConfiguration.nextIndent("if x", "        "))
        assertEquals("    ", ScribanLanguageConfiguration.nextIndent("x = 1", "    "))
        assertEquals("\t\t", ScribanLanguageConfiguration.nextIndent("if x", "\t"))
        assertEquals("", ScribanLanguageConfiguration.nextIndent("end", "    "))
    }
}
