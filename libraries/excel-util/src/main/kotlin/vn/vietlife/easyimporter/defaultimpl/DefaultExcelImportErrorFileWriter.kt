package vn.vietlife.easyimporter.defaultimpl

import com.alibaba.excel.annotation.ExcelProperty
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.xssf.streaming.SXSSFWorkbook
import org.slf4j.LoggerFactory
import vn.vietlife.easyimporter.ExcelImportErrorFileWriter
import vn.vietlife.easyimporter.dto.DateCellValue
import vn.vietlife.easyimporter.dto.ExcelImportCellError
import java.io.ByteArrayOutputStream
import java.io.InputStream

open class DefaultExcelImportErrorFileWriter<T : Any>(
    private val clazz: Class<T>,
) : ExcelImportErrorFileWriter<T> {

    private val logger = LoggerFactory.getLogger(this.javaClass)

    override fun writeError(
        successList: MutableList<T>,
        errors: List<ExcelImportCellError>,
        importFile: InputStream,
    ): ByteArray {
        val outputStream = ByteArrayOutputStream()
        val sortedErrors = errors.sortedBy { it.rowIndex }
        val rowErrors = sortedErrors.groupBy { it.rowIndex }

        // Đọc header từ annotation @ExcelProperty
        val headers = clazz.declaredFields
            .mapNotNull { it.getAnnotation(ExcelProperty::class.java) }
            .flatMap { it.value.toList() }

        val workbook = SXSSFWorkbook()
        val sheet = workbook.createSheet("Import Result")

        // Ghi header
        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { i, title ->
            headerRow.createCell(i).setCellValue(title)
        }

        val errorStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.RED.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
        }

        val dateFormat = workbook.createDataFormat()

        // Ghi data
        rowErrors.values.forEachIndexed { idx, rowErrList ->
            val cellErrors = rowErrList.groupBy { it.columnIndex }
            val rowRawData = rowErrList.first().rowRawData
            val row = sheet.createRow(idx + 1)

            rowRawData.forEachIndexed { colIdx, value ->
                val cell = row.createCell(colIdx)
                val isError = cellErrors.containsKey(colIdx)

                if (isError) {
                    cell.cellStyle = errorStyle
                    cell.setCellValue(cellErrors[colIdx]!!.joinToString("; \n") { it.message })
                } else {
                    when (value) {
                        is DateCellValue -> {
                            val style = workbook.createCellStyle()
                            style.dataFormat = dateFormat.getFormat(value.format)
                            cell.cellStyle = style
                            cell.setCellValue(value.date)
                        }

                        is Number -> cell.setCellValue(value.toDouble())
                        is Boolean -> cell.setCellValue(value)
                        is String -> cell.setCellValue(value)
                        null -> cell.setBlank()
                        else -> cell.setCellValue(value.toString())
                    }
                }
            }
        }

        workbook.write(outputStream)
        workbook.close()
        return outputStream.toByteArray()
    }
}