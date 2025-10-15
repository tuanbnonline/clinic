package vn.vietlife.importer.jxls.reader

enum class ErrorImportType(private val code: String) {
    WRONG_FORMAT("dataType"),
    NO_VALUE("Bắt buộc nhập")
}