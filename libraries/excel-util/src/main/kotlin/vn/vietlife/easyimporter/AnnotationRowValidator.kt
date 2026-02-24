package vn.vietlife.easyimporter

import com.alibaba.excel.annotation.ExcelProperty
import com.alibaba.excel.context.AnalysisContext
import jakarta.validation.Validator
import org.springframework.stereotype.Component

@Component
class AnnotationRowValidator<T : Any>(
    private val validator: Validator,
) : ExcelImportRowValidator<T> {

    override fun validate(row: T, rowIndex: Int, context: AnalysisContext): List<ExcelImportCellError> {

        val violations = validator.validate(row)

        if (violations.isEmpty()) return emptyList()

        val errors = mutableListOf<ExcelImportCellError>()

        val fieldMap = buildFieldColumnIndexMap(row::class.java, context)

        for (violation in violations) {

            val fieldName = violation.propertyPath.toString()
            val columnIndex = fieldMap[fieldName] ?: 0

            errors.add(
                ExcelImportCellError(
                    rowIndex = rowIndex,
                    columnIndex = columnIndex,
                    message = violation.message
                )
            )
        }

        return errors
    }

    private fun buildFieldColumnIndexMap(
        clazz: Class<*>,
        context: AnalysisContext,
    ): Map<String, Int> {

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

        return result
    }
}