package cool.nofish.scriban.completion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScribanBuiltinsTest {
    @Test
    fun `contains all builtin functions with semantic descriptions`() {
        assertEquals(12, ScribanBuiltins.ROOT_OBJECTS.size)
        assertEquals(21, ScribanBuiltins.MEMBERS.getValue("array").size)
        assertEquals(47, ScribanBuiltins.MEMBERS.getValue("string").size)
        assertEquals(13, ScribanBuiltins.MEMBERS.getValue("math").size)
        assertEquals(13, ScribanBuiltins.MEMBERS.getValue("object").size)
        assertEquals(14, ScribanBuiltins.MEMBERS.getValue("date").size)
        assertEquals(7, ScribanBuiltins.MEMBERS.getValue("timespan").size)
        assertEquals(5, ScribanBuiltins.MEMBERS.getValue("html").size)
        assertEquals(6, ScribanBuiltins.MEMBERS.getValue("regex").size)
        assertEquals(43, ScribanBuiltins.LIQUID_ALIASES.size)

        assertTrue(ScribanBuiltins.ALL.all { it.description.isNotBlank() })
        assertEquals(ScribanBuiltins.ROOT_OBJECTS.size, ScribanBuiltins.ROOT_OBJECTS.map { it.name }.toSet().size)
        assertEquals(ScribanBuiltins.LIQUID_ALIASES.size, ScribanBuiltins.LIQUID_ALIASES.map { it.name }.toSet().size)
        ScribanBuiltins.MEMBERS.forEach { (namespace, hints) ->
            assertEquals("Duplicated members in $namespace", hints.size, hints.map { it.name }.toSet().size)
        }
    }

    @Test
    fun `keeps representative function semantics`() {
        assertDescription("join", "分隔符")
        assertDescription("upcase", "大写")
        assertDescription("round", "四舍五入")
        assertDescription("from_json", "JSON")
        assertDescription("parse", "解析")
        assertDescription("from_days", "天数")
        assertDescription("escape", "HTML")
        assertDescription("match", "匹配")
        assertDescription("include", "渲染")
        assertDescription("upcase", "Liquid")
    }

    private fun assertDescription(name: String, expectedPart: String) {
        assertTrue(
            "Missing semantic hint for $name containing '$expectedPart'",
            ScribanBuiltins.ALL.any { it.name == name && expectedPart in it.description }
        )
    }
}
