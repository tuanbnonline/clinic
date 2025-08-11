package vn.vietlife.import

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.springframework.core.io.ClassPathResource
import org.springframework.core.io.Resource
import java.lang.reflect.Field


class ExcelImporter {
    companion object {
        fun <T> importExcel(workbook: Workbook, clazz: Class<T>, sheetIdx: Int = 0): List<T> {
            if (!clazz.isAnnotationPresent(ExcelClass::class.java)) {
                throw IllegalArgumentException("${clazz.simpleName} is not an annotation ExcelClass")
            }

            val sheet: Sheet = workbook.getSheetAt(sheetIdx)
            val rowIterator: Iterator<Row> = sheet.iterator()
            if (!rowIterator.hasNext()) {
                workbook.close()
                return emptyList()
            }
            val headerRow = rowIterator.next()
            val columnMapping: MutableMap<Int, Field> = mutableMapOf()
            val mapColumnNameField = getMapColumnNameToFields(clazz)
            // Ánh xạ tiêu đề với thuộc tính class
            for (cell in headerRow) {
                val columnName = cell.stringCellValue.trim().lowercase()
                mapColumnNameField[columnName]?.let {
                    it.isAccessible = true
                    columnMapping[cell.columnIndex] = it
                }
            }
            return importExcelUseColumnMapping(workbook, columnMapping, clazz, sheetIdx)
        }

        fun <T> importExcel(
            workbook: Workbook,
            clazz: Class<T>,
            mapColumnField: Map<String, String>,
            sheetIdx: Int = 0,
        ): List<T> {
            val sheet: Sheet = workbook.getSheetAt(sheetIdx)
            val rowIterator: Iterator<Row> = sheet.iterator()
            if (!rowIterator.hasNext()) {
                workbook.close()
                return emptyList()
            }
            val headerRow = rowIterator.next()
            val columnMapping = mutableMapOf<Int, Field>()

            val mapFieldNameField: Map<String, Field> = getMapFieldNameToFields(clazz)
            headerRow.forEach {
                val columnName = it.stringCellValue.trim().lowercase()
                val fieldName = mapColumnField[columnName] ?: return@forEach
                val field = mapFieldNameField[fieldName] ?: return@forEach
                columnMapping[it.columnIndex] = field
            }
            return importExcelUseColumnMapping(workbook, columnMapping, clazz, sheetIdx)
        }

        fun <T> importExcel(
            workbook: Workbook,
            clazz: Class<T>,
            template: String,
            sheetIdx: Int = 0,
        ): List<T> {
            val resource: Resource = ClassPathResource("import/map-column-field/$template")

            // Read JSON file and convert to Map
            val objectMapper = ObjectMapper()
            val jsonMap: Map<String, String> =
                objectMapper.readValue(resource.inputStream, object : TypeReference<Map<String, String>>() {})

            // Convert keys to lowercase
            val mapColumnField = jsonMap.mapKeys { it.key.lowercase() }

            return importExcel(
                workbook = workbook,
                clazz = clazz,
                mapColumnField = mapColumnField,
                sheetIdx = sheetIdx,
            )
        }

        private fun <T> importExcelUseColumnMapping(
            workbook: Workbook,
            columnMapping: MutableMap<Int, Field>,
            clazz: Class<T>,
            sheetIdx: Int = 0,
        ): List<T> {
            return readSheetByColumnMapping(
                sheet = workbook.getSheetAt(sheetIdx),
                columnMapping = columnMapping,
                clazz = clazz,
                startRow = 2
            ).also {
                workbook.close()
            }
        }


        private fun <T> readSheetByColumnMapping(
            sheet: Sheet,
            columnMapping: MutableMap<Int, Field>,
            clazz: Class<T>,
            //Gia tri trong file excel/ Dong dau tien cua du lieu (khong phai header)
            startRow: Int = 1,
        ): List<T> {
            val startRowIndex = startRow - 1
            val resultList: MutableList<T> = mutableListOf()
            val rowIterator: Iterator<Row> = sheet.iterator()

            if (!rowIterator.hasNext()) {
                return resultList
            }
            //Bo qua cac dong thua
            for (i in 0..<startRowIndex) {
                if (rowIterator.hasNext()) rowIterator.next()
            }

            while (rowIterator.hasNext()) {
                val row = rowIterator.next()
                val instance: T = clazz.getDeclaredConstructor().newInstance()
                for ((columnIndex, field) in columnMapping) {
                    val cell: Cell? = row.getCell(columnIndex)
                    if (cell != null) {
                        setFieldValue(instance, field, cell)
                    }
                }
                resultList.add(instance)
            }
            return resultList
        }


        private fun getMapColumnNameToFields(clazz: Class<*>): Map<String, Field> {
            return clazz.declaredFields.associateBy {
                val annotation = it.getAnnotation(ExcelColumn::class.java)
                annotation.headerName.trim().lowercase()
            }
        }

        private fun getMapFieldNameToFields(clazz: Class<*>): Map<String, Field> {
            return clazz.declaredFields.associateBy {
                it.name
            }
        }

        //Bat loi import o day
        private fun <T> setFieldValue(instance: T, field: Field, cell: Cell) {
            field.isAccessible = true // Allow setting private fields

            when (cell.cellType) {
                CellType.STRING -> {
                    val stringValue = cell.stringCellValue.trim()
                    when (field.type) {
                        Int::class.java, Integer::class.java -> field.set(instance, stringValue.toIntOrNull() ?: 0)
                        Double::class.java, java.lang.Double::class.java -> field.set(
                            instance,
                            stringValue.toDoubleOrNull() ?: 0.0
                        )

                        java.lang.Boolean::class.java, Boolean::class.java -> field.set(
                            instance,
                            stringValue.toBooleanStrictOrNull() ?: false
                        )

                        else -> field.set(instance, stringValue) // Default to string
                    }
                }

                CellType.NUMERIC -> {
                    when (field.type) {
                        Int::class.java, Integer::class.java -> field.set(instance, cell.numericCellValue.toInt())
                        Double::class.java, java.lang.Double::class.java -> field.set(instance, cell.numericCellValue)
                        java.util.Date::class.java -> field.set(instance, cell.dateCellValue) // Handle date
                        else -> field.set(instance, cell.numericCellValue) // Default to number
                    }
                }

                CellType.BOOLEAN -> field.set(instance, cell.booleanCellValue)

                CellType.FORMULA -> {
                    val evaluator = cell.sheet.workbook.creationHelper.createFormulaEvaluator()
                    val evaluatedCell = evaluator.evaluate(cell)

                    when (evaluatedCell.cellType) {
                        CellType.STRING -> field.set(instance, evaluatedCell.stringValue)
                        CellType.NUMERIC -> field.set(instance, evaluatedCell.numberValue)
                        CellType.BOOLEAN -> field.set(instance, evaluatedCell.booleanValue)
                        else -> field.set(instance, null)
                    }
                }

                CellType.BLANK, CellType.ERROR -> field.set(instance, null)

                else -> field.set(instance, null)
            }
        }

    }
}