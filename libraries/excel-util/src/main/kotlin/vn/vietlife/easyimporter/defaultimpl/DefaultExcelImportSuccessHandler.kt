package vn.vietlife.easyimporter.defaultimpl

import vn.vietlife.easyimporter.ExcelImportSuccessHandler


class DefaultExcelImportSuccessHandler<T : Any>(
) : ExcelImportSuccessHandler<T> {
    override fun handle(data: List<T>) {}
}