package vn.vietlife.easyimporter

interface ExcelImportSuccessHandler<T> {
    fun handle(data: List<T>)
}