package vn.vietlife.reportservice.utils

import net.sf.jasperreports.engine.JRDataSource
import net.sf.jasperreports.engine.JREmptyDataSource
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter
import net.sf.jasperreports.export.SimpleExporterInput
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration
import java.io.ByteArrayOutputStream

object ExportExcel {
    fun exportToExcel(
        jrxmlPath: String,
        params: Map<String, Any?>,
        dataSource: JRDataSource = JREmptyDataSource(),
    ): ByteArray {
        val jrxmlStream = javaClass.getResourceAsStream(jrxmlPath)
            ?: throw IllegalArgumentException("Không tìm thấy template: $jrxmlPath")

        val jasperReport = JasperCompileManager.compileReport(jrxmlStream)
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource)

        val outputStream = ByteArrayOutputStream()
        val exporter = JRXlsxExporter()

        exporter.setExporterInput(SimpleExporterInput(jasperPrint))
        exporter.exporterOutput = SimpleOutputStreamExporterOutput(outputStream)

        val config = SimpleXlsxReportConfiguration().apply {
            isDetectCellType = true           // Tự động định dạng kiểu dữ liệu
            isCollapseRowSpan = true          // Gộp hàng nếu cần
            isWhitePageBackground = false
            isRemoveEmptySpaceBetweenRows = true
            isRemoveEmptySpaceBetweenColumns = true
            isIgnoreGraphics = false
            isOnePagePerSheet = false
            isWrapText = true
            isAutoFitRow = true
        }

        exporter.setConfiguration(config)
        exporter.exportReport()

        return outputStream.toByteArray()
    }
}