package vn.vietlife.easyimporter.dto

data class ExcelImportCellError(
    val rowIndex: Int,
    val columnIndex: Int,
    val message: String,
    val errorData: Any? = null,
    val cellRawData: Any? = null,
    val rowRawData: List<Any?> = emptyList(),
)
