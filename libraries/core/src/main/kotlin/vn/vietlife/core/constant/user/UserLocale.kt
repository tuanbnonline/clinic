package vn.vietlife.core.constant.user

enum class UserLocale(val value: String) {
    VIETNAMESE("vi_VN"),
    ENGLISH("en_US");

    companion object {
        fun fromValue(value: String): UserLocale =
            entries.find { it.value == value }
                ?: throw IllegalArgumentException("Unknown locale: $value")
    }
}