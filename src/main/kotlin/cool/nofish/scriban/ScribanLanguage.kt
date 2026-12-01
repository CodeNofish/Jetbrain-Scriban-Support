package cool.nofish.scriban

import com.intellij.lang.Language

class ScribanLanguage : Language(ID) {
    companion object {
        const val ID = "Scriban"

        @JvmField
        val INSTANCE = ScribanLanguage()
    }
}
