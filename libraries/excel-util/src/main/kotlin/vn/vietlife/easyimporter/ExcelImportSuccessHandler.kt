package vn.vietlife.easyimporter

fun interface ExcelImportSuccessHandler<T> {
    fun handle(data: List<T>)
}