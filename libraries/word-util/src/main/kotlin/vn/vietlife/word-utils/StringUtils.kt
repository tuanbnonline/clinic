package vn.vietlife.`word-utils`

class StringUtils {

    fun upperCase(text: String?): String {
        return text?.uppercase() ?: ""
    }

    fun lowerCase(text: String?): String {
        return text?.lowercase() ?: ""
    }
}