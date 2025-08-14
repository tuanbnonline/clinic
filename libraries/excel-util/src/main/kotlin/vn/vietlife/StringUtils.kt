package vn.vietlife

import org.jxls.common.PublicContext

class StringUtils : ANeedsPublicContext() {
    private var context: PublicContext? = null

    override val functionName = "StringUtils"


    fun upperCase(text: String?): String {
        return text?.uppercase() ?: ""
    }

    fun lowerCase(text: String?): String {
        return text?.lowercase() ?: ""
    }

    fun joinArrStr(arr: Array<String?>?): String {
        return arr?.joinToString() ?: ""
    }

    fun genderLabel(value: Int?): String {
        return when (value) {
            0 -> "Nữ"
            1 -> "Nam"
            else -> "Unknown"
        }
    }


    override fun setPublicContext(context: PublicContext?) {
        this.context = context
    }

}