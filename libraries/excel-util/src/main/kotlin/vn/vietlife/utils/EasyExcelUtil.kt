package vn.vietlife.utils

import com.alibaba.excel.EasyExcel
import com.alibaba.excel.ExcelWriter
import com.alibaba.excel.context.AnalysisContext
import com.alibaba.excel.read.listener.ReadListener
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import com.alibaba.excel.write.handler.WriteHandler
import com.alibaba.excel.write.metadata.style.WriteCellStyle
import com.alibaba.excel.write.metadata.style.WriteFont
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy
import com.alibaba.excel.write.handler.SheetWriteHandler
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder
import org.apache.poi.ss.usermodel.*
import org.apache.poi.ss.util.CellRangeAddress
import java.time.LocalDate
import java.time.ZoneId

object EasyExcelUtil {

    private val logger = LoggerFactory.getLogger(EasyExcelUtil::class.java)

    private val dateStyleCache = mutableMapOf<String, CellStyle>()

    /**
     * Write an Excel file based on a predefined template
     *
     * @param templateStream InputStream of the Excel template (.xlsx)
     * @param data           List of data objects to be filled into the Excel file
     * @param clazz          DTO class used for Excel mapping
     * @param sheetName      Target sheet name (default: Sheet1)
     *
     * @return ByteArray     Generated Excel file as byte array
     *                       Returns null if templateStream is null or data is empty
     */
    fun <T : Any> writeExcelFromTemplate(
        templateStream: InputStream?,
        data: List<T>,
        clazz: Class<T>,
        sheetName: String = "Sheet1"
    ): ByteArray? {

        // Do not generate file if template is missing or data is empty
        if (templateStream == null || data.isEmpty()) return null

        // Output stream to store generated Excel file in memory
        val outputStream = ByteArrayOutputStream()

        try {
            EasyExcel.write(outputStream, clazz)
                .withTemplate(templateStream)
                .sheet(sheetName)
                .doFill(data)
        } catch (ex: Exception) {
            logger.error("EasyExcel.writeExcelFromTemplate failed: ${ex.message}", ex)
            throw RuntimeException("Failed to write Excel template", ex)
        }

        // Return generated Excel file as byte array
        return outputStream.toByteArray()
    }

    /**
     * Write an Excel file without using a template
     *
     * @param data       List of data objects to be written into the Excel file
     * @param clazz      DTO class used for Excel mapping
     * @param sheetName  Target sheet name (default: Sheet1)
     *
     * @return ByteArray Generated Excel file as byte array
     *                   Returns null if data is empty
     */
    fun <T : Any> writeExcel(
        data: List<T>,
        clazz: Class<T>,
        sheetName: String = "Sheet1"
    ): ByteArray? {

        // Do not generate file if data is empty
        if (data.isEmpty()) return null

        // Output stream to store generated Excel file in memory
        val outputStream = ByteArrayOutputStream()

        try {
            EasyExcel.write(outputStream, clazz)
                .sheet(sheetName)
                .doWrite(data)
        } catch (ex: Exception) {
            logger.error("EasyExcel.writeExcel failed: ${ex.message}", ex)
            throw RuntimeException("Failed to write Excel file", ex)
        }

        // Return generated Excel file as byte array
        return outputStream.toByteArray()
    }

    /**
     * Write Excel file directly to HTTP response using EasyExcel.
     *
     * @param data      List of data objects to be written into Excel
     * @param dataClass Class type of data object (used by EasyExcel for mapping)
     * @param response  HttpServletResponse to stream Excel file to client
     * @param sheetName Name of the Excel sheet (default: "Sheet1")
     * @param fileName  Name of the exported Excel file (default: "export.xlsx")
     */
    fun <T : Any> writeExcelToResponse(
        data: List<T>,
        dataClass: Class<T>,
        response: HttpServletResponse,
        sheetName: String = "Sheet1",
        fileName: String = "export.xlsx"
    ) {
        // Set response content type for Excel (.xlsx)
        response.contentType =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

        // Encode filename to support UTF-8 (Vietnamese, special characters, spaces)
        val encodedFileName =
            URLEncoder.encode(fileName, StandardCharsets.UTF_8.name())
                .replace("+", "%20")

        // Set Content-Disposition header to trigger file download
        response.setHeader(
            "Content-Disposition",
            "attachment; filename*=UTF-8''$encodedFileName"
        )

        try {
            // Write Excel content directly to HTTP output stream
            // This streams data from backend to client without loading file into memory
            EasyExcel.write(response.outputStream, dataClass)
                .sheet(sheetName)
                .apply {
                    createDefaultExcelStyleHandlers().forEach { registerWriteHandler(it as WriteHandler?) }
                    registerWriteHandler(createFreezeHeaderHandler())
                }
                .doWrite(data)

        } catch (ex: Exception) {
            // Log error for debugging and monitoring
            logger.error("Failed to export Excel file: ${ex.message}", ex)

            // Reset response to avoid broken file download
            response.reset()
            response.status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            response.contentType = "application/json"

            // Optional: return error message to client
            response.writer.write(
                """{"message":"Failed to export Excel file"}"""
            )
        } finally {
            // Ensure all data is flushed to client
            response.outputStream.flush()
        }
    }

    /**
     * Read data from an Excel template
     *
     * @param templateStream InputStream of the Excel file
     * @param clazz          DTO class used for Excel mapping
     * @param sheetIndex     Index of the sheet to read (default: first sheet)
     *
     * @return List<T>       List of parsed data objects
     */
    fun <T : Any> readExcelFromTemplate(
        templateStream: InputStream,
        clazz: Class<T>,
        sheetIndex: Int = 0
    ): List<T> {

        // Result list containing parsed Excel rows
        val result = mutableListOf<T>()

        try {
            EasyExcel.read(
                templateStream,
                clazz,
                object : ReadListener<T> {

                    /**
                     * Called for each row read from Excel
                     */
                    override fun invoke(data: T, context: AnalysisContext) {
                        result.add(data)
                    }

                    /**
                     * Called after all rows have been analyzed
                     */
                    override fun doAfterAllAnalysed(context: AnalysisContext) {
                        // No post-processing needed
                    }
                }
            ).sheet(sheetIndex).doRead()

        } catch (ex: Exception) {
            logger.error("EasyExcel.readExcelFromTemplate failed: ${ex.message}", ex)
            throw RuntimeException("Failed to read Excel template", ex)
        }

        // Return parsed data list
        return result
    }

    /**
     * Create common EasyExcel style handlers:
     * 1. Header + content style (font, alignment, wrap)
     * 2. Row height strategy
     * 3. Column set-width strategy
     */
    private fun createDefaultExcelStyleHandlers(): List<Any> {
        // Header style
        val headerStyle = WriteCellStyle().apply {
            horizontalAlignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.CENTER
            wrapped = true
            writeFont = WriteFont().apply {
                fontName = "Times New Roman"
                fontHeightInPoints = 12
                bold = true
            }
        }

        // Content style
        val contentStyle = WriteCellStyle().apply {
            horizontalAlignment = HorizontalAlignment.LEFT
            verticalAlignment = VerticalAlignment.CENTER
            wrapped = true
            writeFont = WriteFont().apply {
                fontName = "Times New Roman"
                fontHeightInPoints = 12
            }
        }

        val horizontalCellStyleStrategy = HorizontalCellStyleStrategy(headerStyle, contentStyle)
        val columnWidthStrategy = SimpleColumnWidthStyleStrategy(20)

        return listOf(horizontalCellStyleStrategy, columnWidthStrategy)
    }

    /**
     * WriteHandler to freeze the first row
     */
    private fun createFreezeHeaderHandler(freezeRows: Int = 1): SheetWriteHandler {
        return object : SheetWriteHandler {
            override fun beforeSheetCreate(
                writeWorkbookHolder: WriteWorkbookHolder?,
                writeSheetHolder: WriteSheetHolder?
            ) {
            }

            override fun afterSheetCreate(
                writeWorkbookHolder: WriteWorkbookHolder?,
                writeSheetHolder: WriteSheetHolder?
            ) {
                writeSheetHolder?.sheet?.createFreezePane(0, freezeRows)
            }
        }
    }

    fun <T, D> writeExcelWithDynamicColumns(
        templateStream: InputStream,
        data: List<T>,
        clazz: Class<T>,
        fixedColumnCount: Int,
        sheetName: String = "Sheet1",
        detailExtractor: (T) -> List<D>,
        detailWriter: (row: Row, startCol: Int, detail: D) -> Unit,
        detailHeaders: List<String>,
        fixedWriter: (row: Row, item: T) -> Unit,
        headerTitleProvider: (index: Int) -> String,
    ): ByteArray {

        if (data.isEmpty()) {
            throw RuntimeException("no data")
        }

        val outputStream = ByteArrayOutputStream()
        var writer: ExcelWriter? = null

        try {

            writer = EasyExcel.write(outputStream, clazz)
                .withTemplate(templateStream)
                .inMemory(true)
                .build()

            val sheetHolder = EasyExcel.writerSheet(sheetName)
                .needHead(false)
                .build()
            writer.write(emptyList<T>(), sheetHolder)

            val workbook =
                writer.writeContext().writeWorkbookHolder().workbook
            val sheet = workbook.getSheetAt(0)

            // 👉 HEADER + DATA = POI
            writeDynamicColumns(
                sheet = sheet,
                data = data,
                fixedColumnCount = fixedColumnCount,
                detailExtractor = detailExtractor,
                detailWriter = detailWriter,
                detailHeaders = detailHeaders,
                fixedWriter = fixedWriter,
                headerRowIndex = 0,
                subHeaderRowIndex = 1,
                dataStartRowIndex = 2,
                headerTitleProvider,
            )

        } catch (ex: Exception) {
            logger.error("EasyExcel.writeExcelWithDynamicColumns failed: ${ex.message}", ex)
            throw RuntimeException("Failed to read Excel template", ex)
        } finally {
            try {
                writer?.finish()
                templateStream.close()
                outputStream.close()
            } catch (ignore: Exception) {
            }
        }
        return outputStream.toByteArray()
    }

    private fun <T, D> writeDynamicColumns(
        sheet: Sheet,
        data: List<T>,
        fixedColumnCount: Int,
        detailExtractor: (T) -> List<D>,
        detailWriter: (row: Row, startCol: Int, detail: D) -> Unit,
        detailHeaders: List<String>,
        fixedWriter: (row: Row, item: T) -> Unit,
        headerRowIndex: Int,
        subHeaderRowIndex: Int,
        dataStartRowIndex: Int,
        headerTitleProvider: (index: Int) -> String,
    ) {

        try {

            val workbook = sheet.workbook

            // ===== HEADER STYLE =====
            val headerFont = workbook.createFont().apply {
                fontName = "Times New Roman"
                bold = true
            }

            val headerStyle = workbook.createCellStyle().apply {
                setFont(headerFont)
                alignment = HorizontalAlignment.CENTER
                verticalAlignment = VerticalAlignment.CENTER
                wrapText = true
            }

            val maxDetail = data.maxOfOrNull { detailExtractor(it).size } ?: 0
            val columnsPerDetail = detailHeaders.size

            val headerRow = sheet.getRow(headerRowIndex) ?: sheet.createRow(headerRowIndex)
            val subHeaderRow = sheet.getRow(subHeaderRowIndex) ?: sheet.createRow(subHeaderRowIndex)

            headerRow.heightInPoints = 28f
            subHeaderRow.heightInPoints = 45f

            // ===== HEADER LEVEL 1 & 2 =====
            repeat(maxDetail) { i ->
                val startCol = fixedColumnCount + i * columnsPerDetail
                val endCol = startCol + columnsPerDetail - 1

                // Header dòng 1 (merge)
                sheet.addMergedRegion(
                    CellRangeAddress(
                        headerRowIndex,
                        headerRowIndex,
                        startCol,
                        endCol
                    )
                )

                for (col in startCol..endCol) {
                    val cell = headerRow.getCell(col) ?: headerRow.createCell(col)
                    if (col == startCol) {
                        cell.setCellValue(headerTitleProvider(i))
                    }
                    cell.cellStyle = headerStyle
                }

                // Header of second row
                detailHeaders.forEachIndexed { idx, title ->
                    subHeaderRow.createCell(startCol + idx).apply {
                        setCellValue(title)
                        cellStyle = headerStyle
                    }
                }
            }

            // ===== DATA =====
            data.forEachIndexed { index, item ->
                val rowIndex = dataStartRowIndex + index
                val row = sheet.getRow(rowIndex) ?: sheet.createRow(rowIndex)

                fixedWriter(row, item)

                detailExtractor(item).forEachIndexed { detailIndex, detail ->
                    val startCol = fixedColumnCount + detailIndex * columnsPerDetail
                    detailWriter(row, startCol, detail)
                }
            }
        } catch (ex: Exception) {
            logger.error("EasyExcel.writeDynamicColumns failed: ${ex.message}", ex)
            throw RuntimeException("Failed to read Excel template", ex)
        }
    }

    fun Row.setLocalDate(
        colIndex: Int,
        localDate: LocalDate?,
        templateDataRowIndex: Int
    ) {
        try {
            val cell = getCell(colIndex) ?: createCell(colIndex)

            if (localDate == null) {
                cell.setCellValue("")
                return
            }

            cell.setCellValue(
                java.util.Date.from(
                    localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()
                )
            )

            val cacheKey = "$colIndex-$templateDataRowIndex"

            val style = dateStyleCache.getOrPut(cacheKey) {
                val workbook = sheet.workbook
                val dataFormat = workbook.creationHelper
                    .createDataFormat()
                    .getFormat("dd/MM/yyyy")

                workbook.createCellStyle().apply {
                    sheet.getRow(templateDataRowIndex)
                        ?.getCell(colIndex)
                        ?.cellStyle
                        ?.let { cloneStyleFrom(it) }

                    this.dataFormat = dataFormat

                    // font
                    val font = workbook.createFont().apply {
                        fontName = "Times New Roman"
                        fontHeightInPoints = 12
                    }
                    setFont(font)
                }
            }

            cell.cellStyle = style

        } catch (ex: Exception) {
            logger.error(
                "EasyExcel.setLocalDate failed at row=$rowNum col=$colIndex",
                ex
            )
        }
    }

}
