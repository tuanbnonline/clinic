package vn.vietlife.importer.function_interface

import org.apache.poi.ss.formula.functions.T
import vn.vietlife.importer.jxls.reader.ReadImportResponse

fun interface SetScalarValueForEntity<T> {
    fun setScalarValueForEntity(result: ReadImportResponse<T>, enumType: Enum<*>?)

}