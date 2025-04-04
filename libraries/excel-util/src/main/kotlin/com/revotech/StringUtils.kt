package com.revotech

import org.jxls.common.NeedsPublicContext
import org.jxls.common.PublicContext

class StringUtils : NeedsPublicContext {
    private var context: PublicContext? = null


    fun upperCase(text: String?): String {
        return text?.uppercase() ?: ""
    }

    fun lowerCase(text: String?): String {
        return text?.lowercase() ?: ""
    }


    override fun setPublicContext(context: PublicContext?) {
        this.context = context
    }

}