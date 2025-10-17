package vn.vietlife.importer.jxls.reader


enum class DataType(private val vnType: String) {
    INTEGER("số nguyên"),
    DOUBLE("số thực"),
    BIGDECIMAL("số thực"),
    DATE("Ngày tháng năm"),
    INSTANT("Ngày tháng năm"),
    YEAR("YYYY");

    companion object {
        fun getVnDataType(type: String): String {
            val dataType = entries.firstOrNull {
                type.equals(it.name, ignoreCase = true)
            }
            if (dataType != null) {
                return dataType.vnType
            }
            return "Chưa khai báo kiểu dữ liệu"
        }
    }
}