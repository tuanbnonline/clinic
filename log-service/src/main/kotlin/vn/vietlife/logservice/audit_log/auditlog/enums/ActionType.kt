package vn.vietlife.logservice.audit_log.auditlog.enums

enum class ActionType(val label: String) {
    LOGIN("Đăng nhập"),
    LOGOUT("Đăng xuất"),
    REFRESH_TOKEN("Làm mới token");

    companion object {
        fun getLabel(value: String?, defaultValue: String = ""): String {
            if (value.isNullOrBlank()) return defaultValue
            return entries
                .firstOrNull { it.name == value }
                ?.label
                ?: defaultValue
        }
    }
}
