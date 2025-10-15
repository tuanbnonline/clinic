package vn.vietlife.importer.jxls.reader.sample


enum class FileType(
    private val extension: String? = null,
    private val mimeType: String? = null,
) {
    XLS(".xls", "application/vnd.ms-excel"),
    XLSX(".xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");


    companion object {
        fun getMimeType(extension: String?): String {
            return FileType.entries.firstOrNull {
                it.extension == extension
            }?.mimeType!!
        }
    }
}