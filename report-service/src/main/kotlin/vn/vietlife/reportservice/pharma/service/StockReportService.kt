package vn.vietlife.reportservice.pharma.service

import jakarta.transaction.Transactional
import net.sf.jasperreports.engine.JREmptyDataSource
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter
import net.sf.jasperreports.export.SimpleExporterInput
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.service.CategoryReportService
import vn.vietlife.reportservice.pharma.dto.dataobject.StockSupplierJasperObject
import vn.vietlife.reportservice.pharma.repository.StockReportRepository
import vn.vietlife.reportservice.utils.NumberToVietnamese
import vn.vietlife.utils.mapper.toMapParams
import java.io.ByteArrayOutputStream
import java.util.*


@Service
@Transactional
class StockReportService(
    private val stockReportRepository: StockReportRepository,
    private val categoryReportService: CategoryReportService,
) {
    private fun getStockSupplier(stockDocumentId: UUID): StockSupplierJasperObject {


        return StockSupplierJasperObject(
            general = stockReportRepository.getStockSupplierGeneral(stockDocumentId),
            details = stockReportRepository.getStockSupplierDetails(stockDocumentId)
        )
    }

    private fun getStockDisposal() {

    }


    fun exportStockSupplierPdf(stockDocumentId: UUID): ByteArray {
        val rs = getStockSupplier(stockDocumentId)

        val jrxml = javaClass.getResourceAsStream("/jasper-templates/stock-document/stock-supplier.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val params = mutableMapOf<String, Any?>().also {
            it.putAll(categoryReportService.site())
            rs.general?.toMapParams()?.let { it1 -> it.putAll(it1) }
            it["DETAILS"] = JRBeanCollectionDataSource(rs.details)
            it["TOTAL_PAYMENT_STRING"] = NumberToVietnamese.readNumber(rs.general?.totalPayment?.toLong() ?: 0)
        }
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, JREmptyDataSource())
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun exportStockSupplierExcel(stockDocumentId: UUID): ByteArray {
        val rs = getStockSupplier(stockDocumentId)
        val jrxml = javaClass.getResourceAsStream("/jasper-templates/stock-document/stock-supplier-excel.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val params = mutableMapOf<String, Any?>().also {
            it.putAll(categoryReportService.site())
            rs.general?.toMapParams()?.let { it1 -> it.putAll(it1) }
            it["DETAILS"] = JRBeanCollectionDataSource(rs.details)
        }

        //FILL data
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, JREmptyDataSource())

        val outputStream = ByteArrayOutputStream()
        val exporter = JRXlsxExporter()

        exporter.setExporterInput(SimpleExporterInput(jasperPrint))
        exporter.exporterOutput = SimpleOutputStreamExporterOutput(outputStream)

        val config = SimpleXlsxReportConfiguration().apply {
            isDetectCellType = true           // tự động định dạng kiểu dữ liệu
            isCollapseRowSpan = false
            isWhitePageBackground = false
            isRemoveEmptySpaceBetweenRows = true
            isIgnoreGraphics = false
            isOnePagePerSheet = false
            isRemoveEmptySpaceBetweenColumns = true
            isCollapseRowSpan = true
        }
        exporter.setConfiguration(config)
        exporter.exportReport()

        return outputStream.toByteArray()
    }

    fun exportStockDisposalPdf(): ByteArray {
        val jrxml = javaClass.getResourceAsStream("/jasper-templates/stock-document/stock-disposal.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val params = mutableMapOf<String, Any?>().also {
            it.putAll(categoryReportService.site())

        }
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, JREmptyDataSource())
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }
}