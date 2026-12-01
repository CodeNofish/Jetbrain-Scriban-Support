package cool.nofish.scriban.editor

object ScribanLanguageConfiguration {
    val bracketPairs: List<Pair<Char, Char>> = listOf('(' to ')', '[' to ']', '{' to '}')

    val autoClosePairs: Map<Char, Char> = bracketPairs.toMap() + mapOf(
        '"' to '"',
        '\'' to '\'',
        '`' to '`'
    )

    val surroundPairs: Map<Char, Char> = autoClosePairs

    const val LINE_COMMENT_PREFIX: String = "#"
    const val BLOCK_COMMENT_PREFIX: String = "{%{"
    const val BLOCK_COMMENT_SUFFIX: String = "}%}"

    val indentIncrease: Regex = Regex("""^\s*(func|else\s+if|if|else|for|while|capture|with|wrap|when|case)\b.*$""")
    val indentDecrease: Regex = Regex("""^\s*(end|else|else\s+if|case)\b[^;]*$""")

    fun autoClose(char: Char): Char? = autoClosePairs[char]

    fun surround(char: Char): Char? = surroundPairs[char]

    fun shouldIncreaseIndent(line: String): Boolean = indentIncrease.matches(line.trimEnd())

    fun shouldDecreaseIndent(line: String): Boolean = indentDecrease.matches(line.trimEnd())

    fun leadingWhitespace(line: String): String = line.takeWhile(Char::isWhitespace)

    fun indentationUnit(line: String): String = if ('\t' in line) "\t" else "    "

    fun nextIndent(previousLine: String, currentIndent: String): String {
        val unit = indentationUnit(previousLine + currentIndent)
        return when {
            shouldDecreaseIndent(previousLine) -> currentIndent.removeSuffix(unit)
            shouldIncreaseIndent(previousLine) -> currentIndent + unit
            else -> currentIndent
        }
    }
}
