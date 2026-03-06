package vn.vietlife.easyimporter.defaultimpl

import vn.vietlife.easyimporter.ExcelImportSuccessHandler


class DefaultExcelImportSuccessHandler<T : Any>(
    private val clazz: Class<T>,
) : ExcelImportSuccessHandler<T> {
    override fun handle(data: List<T>) {}
}