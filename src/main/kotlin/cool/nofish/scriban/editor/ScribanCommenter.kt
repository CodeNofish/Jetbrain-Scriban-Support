package cool.nofish.scriban.editor

import com.intellij.lang.Commenter

class ScribanCommenter : Commenter {
    override fun getLineCommentPrefix(): String = ScribanLanguageConfiguration.LINE_COMMENT_PREFIX

    override fun getBlockCommentPrefix(): String = ScribanLanguageConfiguration.BLOCK_COMMENT_PREFIX

    override fun getBlockCommentSuffix(): String = ScribanLanguageConfiguration.BLOCK_COMMENT_SUFFIX

    override fun getCommentedBlockCommentPrefix(): String? = null

    override fun getCommentedBlockCommentSuffix(): String? = null
}
