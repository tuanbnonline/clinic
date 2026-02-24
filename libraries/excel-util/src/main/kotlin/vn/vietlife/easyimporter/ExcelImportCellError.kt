package vn.vietlife.easyimporter

data class ExcelImportCellError(
    val rowIndex: Int,
    val columnIndex: Int,
    val message: String,
    val data: Any? = null,
)
