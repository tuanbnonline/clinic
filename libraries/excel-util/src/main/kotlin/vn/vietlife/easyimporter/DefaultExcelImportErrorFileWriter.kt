package vn.vietlife.easyimporter

import com.alibaba.excel.EasyExcel
import com.alibaba.excel.write.handler.CellWriteHandler
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext
import org.apache.poi.ss.usermodel.DateUtil
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import org.slf4j.LoggerFactory
import org.springframework.core.Ordered
import vn.vietlife.easyimporter.converters.DateCellValueConverter
import java.io.ByteArrayOutputStream

open class DefaultExcelImportErrorFileWriter<T : Any>(
    private val clazz: Class<T>,
) : ExcelImportErrorFileWriter<T> {

    private val logger = LoggerFactory.getLogger(this.javaClass)

    override fun writeError(
        successList: List<T>,
        errors: List<ExcelImportCellError>,
    ): ByteArray {

        val outputStream = ByteArrayOutputStream()

        val sortedErrors = errors.sortedBy { it.rowIndex }

        val rowErrors = sortedErrors.groupBy { it.rowIndex }
        val data = mutableListOf<MutableList<Any?>>()
        rowErrors.forEach { (row, errors) ->
            val cellErrors = errors.groupBy { it.columnIndex }
            val rowErrorData: MutableList<Any?> = errors.first().rowRawData.toMutableList()
            cellErrors.forEach { (column, error) ->

                rowErrorData[column] = error.joinToString("; \n") { it.message }
            }
            data.add(rowErrorData)
        }

        EasyExcel.write(outputStream, clazz)
            .registerConverter(DateCellValueConverter())
            .registerWriteHandler(ErrorCellStyleHandler(errors))
            .inMemory(true)
            .sheet("Import Result")
            .doWrite(data)

        return outputStream.toByteArray()
    }
}

class ErrorCellStyleHandler(
    private val errors: List<ExcelImportCellError>,
) : CellWriteHandler, Ordered {
    private val logger = LoggerFactory.getLogger(this.javaClass)


    override fun afterCellDispose(context: CellWriteHandlerContext) {
        if (context.head ?: false) return
        val rowIndex = context.rowIndex
        val columnIndex = context.columnIndex

        val hasError = errors.any {
            it.rowIndex == rowIndex &&
                    it.columnIndex == columnIndex
        }
        val cellData = context.firstCellData
        val writeCellStyle = cellData.getOrCreateStyle()


        val originalValue = context.originalValue
        if (originalValue is DateCellValue) {
            val cell = context.cell
            val workbook = context.writeSheetHolder.sheet.workbook

            logger.info(
                "afterCellDispose col={} cellType={} originalValue={}",
                context.columnIndex,
                cell.cellType,
                originalValue?.javaClass?.name
            )
            val existingStyle = cell.cellStyle
            val newStyle = workbook.createCellStyle()
            newStyle.cloneStyleFrom(existingStyle)
            newStyle.dataFormat = workbook.createDataFormat().getFormat(originalValue.format)
            cell.cellStyle = newStyle
//            // Lấy style từ cellData (KHÔNG new WriteCellStyle mới)
//            val dataFormatData = DataFormatData().apply {
//                index = originalValue.formatIndex
//                format = originalValue.format
//            }
//            writeCellStyle.dataFormatData = dataFormatData
            logger.info(
                "numericValue={} date={}",
                cell.numericCellValue,
                DateUtil.getJavaDate(cell.numericCellValue)
            )
        }

        if (hasError) {

            writeCellStyle.fillForegroundColor = IndexedColors.RED.index
            writeCellStyle.fillPatternType = FillPatternType.SOLID_FOREGROUND

        }

    }

    override fun getOrder(): Int {
        return Ordered.LOWEST_PRECEDENCE
    }

}