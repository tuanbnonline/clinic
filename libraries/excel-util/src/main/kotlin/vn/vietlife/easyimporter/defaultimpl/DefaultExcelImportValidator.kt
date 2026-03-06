package vn.vietlife.easyimporter.defaultimpl

import com.alibaba.excel.annotation.ExcelProperty
import com.alibaba.excel.context.AnalysisContext
import com.alibaba.excel.metadata.data.ReadCellData
import jakarta.validation.Validation
import jakarta.validation.Validator
import vn.vietlife.easyimporter.ExcelImportRowValidator
import vn.vietlife.easyimporter.dto.ExcelImportCellError
import vn.vietlife.easyimporter.utils.getCellRawValue

class DefaultExcelImportValidator<T : Any> : ExcelImportRowValidator<T> {
    private val validator: Validator = Validation.buildDefaultValidatorFactory().validator

    companion object {
        private val cachedClassField: MutableMap<Class<*>, MutableMap<String, Int>> = mutableMapOf()
    }

    override fun validate(row: T, rowIndex: Int, context: AnalysisContext): List<ExcelImportCellError> {

        val violations = validator.validate(row)

        if (violations.isEmpty()) return emptyList()

        val errors = mutableListOf<ExcelImportCellError>()

        val fieldMap = buildFieldColumnIndexMap(row::class.java, context)
        // raw row từ EasyExcel
        val readRowHolder = context.readRowHolder()
        val cellMap = (readRowHolder?.cellMap ?: emptyMap()) as Map<Int, ReadCellData<T>>
        val rowRawData = cellMap.map { getCellRawValue(it.value) }
        for (violation in violations) {

            val fieldName = violation.propertyPath.toString()
            val columnIndex = fieldMap[fieldName] ?: 0


            errors.add(
                ExcelImportCellError(
                    rowIndex = rowIndex,
                    columnIndex = columnIndex,
                    message = violation.message,
                    cellRawData = getCellRawValue(cellMap[columnIndex]),
                    rowRawData = rowRawData
                )
            )
        }

        return errors
    }

    private fun buildFieldColumnIndexMap(
        clazz: Class<*>,
        context: AnalysisContext,
    ): MutableMap<String, Int> {
        return cachedClassField.computeIfAbsent(clazz) {

            val result = mutableMapOf<String, Int>()

            val headMap = context.readSheetHolder()
                .excelReadHeadProperty()
                .headMap

            clazz.declaredFields.forEach { field ->

                val excelProperty = field.getAnnotation(ExcelProperty::class.java)
                    ?: return@forEach

                if (excelProperty.index >= 0) {
                    result[field.name] = excelProperty.index
                    return@forEach
                }

                val headerNames = excelProperty.value

                if (headerNames.isNotEmpty()) {

                    val columnIndex = headMap.entries
                        .firstOrNull { entry ->
                            val headNameList = entry.value.headNameList
                            headNameList.any { it == headerNames[0] }
                        }
                        ?.key

                    if (columnIndex != null) {
                        result[field.name] = columnIndex
                    }
                }
            }

            result
        }
    }
}