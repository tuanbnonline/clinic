package vn.vietlife.easyimporter

import com.alibaba.excel.EasyExcel
import com.alibaba.excel.metadata.Head
import com.alibaba.excel.metadata.data.WriteCellData
import com.alibaba.excel.write.handler.CellWriteHandler
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder
import com.alibaba.excel.write.metadata.holder.WriteTableHolder
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import java.io.ByteArrayOutputStream

class DefaultExcelImportErrorFileWriter<T : Any>(
    private val clazz: Class<T>,
) : ExcelImportErrorFileWriter<T> {

    override fun write(
        originalData: List<T>,
        errors: List<ExcelImportCellError>,
    ): ByteArray {

        val outputStream = ByteArrayOutputStream()

        EasyExcel.write(outputStream, clazz)
            .registerWriteHandler(
                ErrorCellStyleHandler(errors)
            )
            .sheet("Import Result")
            .doWrite(originalData)

        return outputStream.toByteArray()
    }
}

class ErrorCellStyleHandler(
    private val errors: List<ExcelImportCellError>,
) : CellWriteHandler {

    override fun afterCellDispose(
        writeSheetHolder: WriteSheetHolder,
        writeTableHolder: WriteTableHolder?,
        cellDataList: MutableList<WriteCellData<*>>?,
        cell: Cell,
        head: Head?,
        relativeRowIndex: Int?,
        isHead: Boolean,
    ) {

        if (isHead) return

        val rowIndex = cell.rowIndex
        val columnIndex = cell.columnIndex

        val hasError = errors.any {
            it.rowIndex == rowIndex &&
                    it.columnIndex == columnIndex
        }

        if (hasError) {
            val workbook = writeSheetHolder.sheet.workbook
            val style = workbook.createCellStyle()

            style.fillForegroundColor = IndexedColors.RED.index
            style.fillPattern = FillPatternType.SOLID_FOREGROUND

            cell.cellStyle = style
        }
    }
}