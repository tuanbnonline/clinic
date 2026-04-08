package vn.vietlife.utils

import com.alibaba.excel.EasyExcel
import com.alibaba.excel.ExcelWriter
import com.alibaba.excel.context.AnalysisContext
import com.alibaba.excel.read.listener.ReadListener
import com.alibaba.excel.write.handler.SheetWriteHandler
import com.alibaba.excel.write.handler.WriteHandler
import com.alibaba.excel.write.metadata.WriteSheet
import com.alibaba.excel.write.metadata.fill.FillConfig
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder
import com.alibaba.excel.write.metadata.style.WriteCellStyle
import com.alibaba.excel.write.metadata.style.WriteFont
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy
import jakarta.servlet.http.HttpServletResponse
import org.apache.poi.ss.usermodel.*
import org.apache.poi.ss.util.CellRangeAddress
import org.slf4j.LoggerFactory
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.sql.Date
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.springframework.data.domain.Page
import vn.vietlife.exception.NoDataToExportException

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
            throw RuntimeException("Không ghi được mẫu Excel", ex)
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
            throw RuntimeException("Không ghi được file Excel", ex)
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
            throw RuntimeException("Không đọc được mẫu Excel", ex)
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

    fun writeExcelWithTemplate(
        templateStream: InputStream,
        sheetName: String = "Sheet1",
        render: (Sheet) -> Unit
    ): ByteArray {

        dateStyleCache.clear()
        val outputStream = ByteArrayOutputStream()
        val writer: ExcelWriter?

        try {
            writer = EasyExcel.write(outputStream)
                .withTemplate(templateStream)
                .inMemory(true)
                .build()

            val sheetHolder = EasyExcel.writerSheet(sheetName)
                .needHead(false)
                .build()

            writer.write(emptyList<Any>(), sheetHolder)

            val workbook = writer.writeContext()
                .writeWorkbookHolder()
                .workbook

            val sheet = workbook.getSheetAt(0)

            render(sheet)

            writer.finish()

            return outputStream.toByteArray()

        } catch (ex: Exception) {
            logger.error("EasyExcel.writeExcelWithTemplate failed: ${ex.message}", ex)
            throw RuntimeException("Không đọc được mẫu Excel", ex)
        } finally {
            try {
                templateStream.close()
            } catch (_: Exception) {
            }
        }
    }

    fun <T> renderFixedColumns(
        sheet: Sheet,
        data: List<T>,
        startRowIndex: Int,
        fixedWriter: (Row, T) -> Unit
    ) {
        try {
            data.forEachIndexed { index, item ->
                val rowIndex = startRowIndex + index
                val row = sheet.getRow(rowIndex) ?: sheet.createRow(rowIndex)
                fixedWriter(row, item)
            }
        } catch (ex: Exception) {
            logger.error("EasyExcel.renderFixedColumns failed: ${ex.message}", ex)
            throw RuntimeException("Không đọc được mẫu Excel", ex)
        }
    }

    fun <T, D> renderDynamicColumns(
        sheet: Sheet,
        data: List<T>,
        fixedColumnCount: Int,
        detailExtractor: (T) -> List<D>,
        detailHeaders: List<String>,
        fixedWriter: (Row, T) -> Unit,
        detailWriter: (Row, Int, D) -> Unit,
        headerTitleProvider: (Int) -> String,
        headerRowIndex: Int,
        subHeaderRowIndex: Int,
        dataStartRowIndex: Int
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

            // ===== HEADER =====
            repeat(maxDetail) { i ->
                val startCol = fixedColumnCount + i * columnsPerDetail
                val endCol = startCol + columnsPerDetail - 1

                sheet.addMergedRegion(
                    CellRangeAddress(headerRowIndex, headerRowIndex, startCol, endCol)
                )

                for (col in startCol..endCol) {
                    val cell = headerRow.getCell(col) ?: headerRow.createCell(col)
                    if (col == startCol) {
                        cell.setCellValue(headerTitleProvider(i))
                    }
                    cell.cellStyle = headerStyle
                }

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
            logger.error("EasyExcel.renderDynamicColumns failed: ${ex.message}", ex)
            throw RuntimeException("Không đọc được mẫu Excel", ex)
        }
    }

    private fun Row.setDateTimeInternal(
        colIndex: Int,
        instant: Instant?,
        templateDataRowIndex: Int,
        format: String
    ) {
        try {
            val cell = getCell(colIndex) ?: createCell(colIndex)

            if (instant == null) {
                cell.setCellValue("")
                return
            }

            cell.setCellValue(Date.from(instant))

            val cacheKey = "$colIndex-$templateDataRowIndex-$format"

            val style = dateStyleCache.getOrPut(cacheKey) {
                val workbook = sheet.workbook
                val dataFormat = workbook.creationHelper
                    .createDataFormat()
                    .getFormat(format)

                workbook.createCellStyle().apply {
                    sheet.getRow(templateDataRowIndex)
                        ?.getCell(colIndex)
                        ?.cellStyle
                        ?.let { cloneStyleFrom(it) }

                    this.dataFormat = dataFormat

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
                "EasyExcel.setDateTime failed at row=$rowNum col=$colIndex",
                ex
            )
        }
    }

    fun Row.setLocalDate(
        colIndex: Int,
        localDate: LocalDate?,
        templateDataRowIndex: Int
    ) {
        setDateTimeInternal(
            colIndex = colIndex,
            instant = localDate
                ?.atStartOfDay(ZoneId.systemDefault())
                ?.toInstant(),
            templateDataRowIndex = templateDataRowIndex,
            format = "dd/MM/yyyy"
        )
    }

    fun Row.setLocalDateTime(
        colIndex: Int,
        localDateTime: LocalDateTime?,
        templateDataRowIndex: Int
    ) {
        setDateTimeInternal(
            colIndex = colIndex,
            instant = localDateTime
                ?.atZone(ZoneId.systemDefault())
                ?.toInstant(),
            templateDataRowIndex = templateDataRowIndex,
            format = "dd/MM/yyyy HH:mm:ss"
        )
    }


    fun <T> renderFixedColumnsStream(
        sheet: Sheet,
        dataIterator: Iterator<T>,
        startRowIndex: Int,
        fixedWriter: (Row, T) -> Unit
    ) {
        var rowIndex = startRowIndex
        try {
            while (dataIterator.hasNext()) {
                val item = dataIterator.next()
                val row = sheet.getRow(rowIndex) ?: sheet.createRow(rowIndex)
                fixedWriter(row, item)
                rowIndex++
            }
        } catch (ex: Exception) {
            logger.error("EasyExcel.renderFixedColumnsStream failed", ex)
            throw RuntimeException("Không thể render các dòng Excel", ex)
        }
    }

    fun openStreamingWriter(
        outputStream: OutputStream,
        templateStream: InputStream
    ): ExcelWriter {
        return EasyExcel.write(outputStream)
            .withTemplate(templateStream)
            .inMemory(true)
            .build()
    }

    fun getPoiSheet(
        writer: ExcelWriter,
        sheetIndex: Int = 0
    ): Sheet {
        return writer.writeContext()
            .writeWorkbookHolder()
            .workbook
            .getSheetAt(sheetIndex)
    }

    fun renderFixedHeader(
        sheet: Sheet,
        headers: List<String>,
        headerRowIndex: Int = 0
    ) {
        try {
            val workbook = sheet.workbook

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

            val headerRow = sheet.getRow(headerRowIndex)
                ?: sheet.createRow(headerRowIndex)

            headers.forEachIndexed { colIndex, title ->
                val cell = headerRow.createCell(colIndex)
                cell.setCellValue(title)
                cell.cellStyle = headerStyle
            }

        } catch (ex: Exception) {
            logger.error("EasyExcel.renderFixedHeader failed", ex)
            throw RuntimeException("Không thể render header cố định", ex)
        }
    }

    fun renderDynamicHeader(
        sheet: Sheet,
        fixedColumnCount: Int,
        detailHeaders: List<String>,
        maxDetail: Int,
        headerTitleProvider: (Int) -> String = { i -> "Lần ${i + 1}" },
        headerRowIndex: Int = 0,
        subHeaderRowIndex: Int = 1
    ) {
        try {
            val workbook = sheet.workbook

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

            val headerRow = sheet.getRow(headerRowIndex)
                ?: sheet.createRow(headerRowIndex)
            val subHeaderRow = sheet.getRow(subHeaderRowIndex)
                ?: sheet.createRow(subHeaderRowIndex)

            val columnsPerDetail = detailHeaders.size

            repeat(maxDetail) { i ->
                val startCol = fixedColumnCount + i * columnsPerDetail
                val endCol = startCol + columnsPerDetail - 1

                sheet.addMergedRegion(
                    CellRangeAddress(headerRowIndex, headerRowIndex, startCol, endCol)
                )

                for (col in startCol..endCol) {
                    val cell = headerRow.getCell(col) ?: headerRow.createCell(col)
                    if (col == startCol) {
                        cell.setCellValue(headerTitleProvider(i))
                    }
                    cell.cellStyle = headerStyle
                }

                detailHeaders.forEachIndexed { idx, title ->
                    subHeaderRow.createCell(startCol + idx).apply {
                        setCellValue(title)
                        cellStyle = headerStyle
                    }
                }
            }
        } catch (ex: Exception) {
            logger.error("EasyExcel.renderDynamicHeader failed", ex)
            throw RuntimeException("Không thể render header động", ex)
        }
    }

    fun <P, T> streamBySlice(
        pageSize: Int = 1000,
        fetcher: (page: Int, size: Int) -> List<P>,
        mapper: (List<P>) -> List<T>,
        consumer: (List<T>) -> Unit
    ) {
        var page = 0

        while (true) {
            val pageData = fetcher(page, pageSize)
            if (pageData.isEmpty()) break

            val mapped = mapper(pageData)
            if (mapped.isNotEmpty()) {
                consumer(mapped)
            }

            page++
        }
    }

    fun <P, T> streamByPage(
        pageSize: Int = 1000,
        fetcher: (page: Int, size: Int) -> Page<out P>,
        mapper: (index: Int, item: P) -> T,
        consumer: (List<T>) -> Unit
    ) {
        var page = 0
        var rowIndex = 1

        while (true) {
            val pageData = fetcher(page, pageSize)
            if (!pageData.hasContent()) break

            val mapped = pageData.content.map { item ->
                mapper(rowIndex++, item)
            }

            if (mapped.isNotEmpty()) {
                consumer(mapped)
            }

            if (!pageData.hasNext()) break
            page++
        }
    }

    fun <P> validateAndGetFirstList(
        pageSize: Int,
        fetcher: (page: Int, size: Int) -> List<P>
    ): List<P> {
        val firstPage = fetcher(0, pageSize)
        if (firstPage.isEmpty()) {
            throw NoDataToExportException()
        }
        return firstPage
    }

    fun <P> validateAndGetFirstPage(
        pageSize: Int,
        fetcher: (page: Int, size: Int) -> Page<out P>
    ): Page<out P> {
        val firstPage = fetcher(0, pageSize)
        if (!firstPage.hasContent()) {
            throw NoDataToExportException()
        }
        return firstPage
    }

    data class StreamingContext(
        private val writer: ExcelWriter,
        private val sheet: WriteSheet
    ) {

        private val fillConfigNormal = FillConfig.builder()
            .forceNewRow(false)
            .build()

        private val fillConfigForceNewRow = FillConfig.builder()
            .forceNewRow(true)
            .build()

        fun fillRows(data: List<Any>) {
            if (data.isEmpty()) return

            writer.fill(
                data,
                fillConfigNormal,
                sheet
            )
        }

        fun <T> fillRowsGeneric(data: List<T>) {
            if (data.isEmpty()) return

            writer.fill(
                data,
                fillConfigNormal,
                sheet
            )
        }

        fun fillRowsForceNewRow(data: List<Any>) {
            if (data.isEmpty()) return

            writer.fill(
                data,
                fillConfigForceNewRow,
                sheet
            )
        }

        fun finish() {
            writer.finish()
        }
    }

    fun openStreamingContextNoMemory(
        outputStream: OutputStream,
        templateStream: InputStream,
        sheetTab: String
    ): StreamingContext {

        val writer = EasyExcel.write(outputStream)
            .withTemplate(templateStream)
            .build()

        val sheet = EasyExcel.writerSheet(sheetTab).build()

        return StreamingContext(writer, sheet)
    }

}
