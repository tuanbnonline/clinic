package vn.vietlife.reportservice.printcount.enums

enum class PrintTable(val tableName: String) {

    SPECIALIST_EXAMINATION_RESULT("specialist-examination-result");

    companion object {
        /**
         * Convert database table name to enum.
         */
        fun fromTableName(tableName: String): PrintTable =
            entries.firstOrNull { it.tableName == tableName }
                ?: throw IllegalArgumentException("Không xác định được tên bảng: $tableName")
    }
}