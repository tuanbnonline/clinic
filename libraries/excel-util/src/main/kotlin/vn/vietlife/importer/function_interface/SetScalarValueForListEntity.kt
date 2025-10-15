package vn.vietlife.importer.function_interface

import org.apache.poi.ss.formula.functions.T
import vn.vietlife.importer.jxls.reader.ReadImportResponse

fun interface SetScalarValueForListEntity<T> {

    fun setScalarValueForListEntity(result: ReadImportResponse<List<T>>, enumType: Enum<*>?)

    fun applyValueForListEntity(result: List<T>, enumType: Enum<*>?) {
        // default empty implementation
    }
}