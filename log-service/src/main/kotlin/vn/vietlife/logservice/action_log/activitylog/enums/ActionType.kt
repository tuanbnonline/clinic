package vn.vietlife.logservice.action_log.activitylog.enums

enum class ActionType(val label: String) {
    READ("Xem"),
    CREATE("Tạo mới"),
    UPDATE("Cập nhật"),
    DELETE("Xóa");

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
