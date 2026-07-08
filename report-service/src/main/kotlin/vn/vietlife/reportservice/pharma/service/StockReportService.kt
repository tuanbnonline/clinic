package vn.vietlife.reportservice.pharma.service

import org.springframework.transaction.annotation.Transactional
import net.sf.jasperreports.engine.JREmptyDataSource
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.constant.ReportType
import vn.vietlife.reportservice.form.service.CategoryReportService
import vn.vietlife.reportservice.pharma.dto.dataobject.*
import vn.vietlife.reportservice.pharma.repository.StockReportRepository
import vn.vietlife.reportservice.utils.CodeGenerator
import vn.vietlife.reportservice.utils.ExportExcel
import vn.vietlife.reportservice.utils.NumberToVietnamese
import vn.vietlife.reportservice.utils.ReportUtils
import vn.vietlife.utils.mapper.toMapParams
import java.util.*


@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class StockReportService(
    private val stockReportRepository: StockReportRepository,
    private val categoryReportService: CategoryReportService,
    @param:Value("\${barcode.report.url}")
    private val barcodeReportUrl: String,
) {
    private fun getStockSupplier(stockDocumentId: UUID): StockSupplierJasperObject {
        return StockSupplierJasperObject(
            general = stockReportRepository.getStockSupplierGeneral(stockDocumentId),
            details = stockReportRepository.getStockSupplierDetails(stockDocumentId)
        )
    }

    private fun getStockDisposal(stockDocumentId: UUID): StockDisposalJasperObject {
        return StockDisposalJasperObject(
            general = stockReportRepository.getStockDisposalGeneral(stockDocumentId),
            details = stockReportRepository.getStockDisposalDetails(stockDocumentId)
        )
    }


    private fun getStockConsumption(stockDocumentId: UUID): StockConsumptionJasperObject {
        return StockConsumptionJasperObject(
            general = stockReportRepository.getStockConsumptionGeneral(stockDocumentId),
            details = stockReportRepository.getStockConsumptionDetails(stockDocumentId)
        )
    }

    private fun getStockClearance(stockDocumentId: UUID): StockClearanceJasperObject {
        return StockClearanceJasperObject(
            general = stockReportRepository.getStockClearanceGeneral(stockDocumentId),
            details = stockReportRepository.getStockClearanceDetails(stockDocumentId)
        )
    }

    private fun getStockForecast(stockDocumentId: UUID): StockForecastJasperObject {
        return StockForecastJasperObject(
            general = stockReportRepository.getStockForecastGeneral(stockDocumentId),
            details = stockReportRepository.getStockForecastDetails(stockDocumentId)
        )
    }

    private fun getStockTransfer(stockDocumentId: UUID): StockTransferJasperObject {
        return StockTransferJasperObject(
            general = stockReportRepository.getStockTransferGeneral(stockDocumentId),
            details = stockReportRepository.getStockTransferDetails(stockDocumentId)
        )
    }

    private fun getStockPresFee(stockDocumentId: UUID): StockPresFeeJasperObject {
        val general = stockReportRepository.getStockPresFeeGeneral(listOf(stockDocumentId))
        return StockPresFeeJasperObject(
            general = general,
            details = stockReportRepository.getStockPresFeeDetails(general.feeId!!)
        )
    }

    private fun getStockPres(stockDocumentId: UUID): StockPresJasperObject {
        return StockPresJasperObject(
            general = stockReportRepository.getStockPresGeneral(stockDocumentId),
            details = stockReportRepository.getStockPresDetails(stockDocumentId)
        )
    }


    fun exportStockSupplierPdf(stockDocumentId: UUID): ByteArray {
        val rs = getStockSupplier(stockDocumentId)

        val jrxml = javaClass.getResourceAsStream("/jasper-templates/stock-document/stock-supplier.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val params = mutableMapOf<String, Any?>().also {
            rs.general?.toMapParams()?.let { it1 -> it.putAll(it1) }
        }
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, JREmptyDataSource())
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun exportStockSupplierExcel(stockDocumentId: UUID): ByteArray {
        val rs = getStockSupplier(stockDocumentId)
        val jrxmlPath = "/jasper-templates/stock-document/stock-supplier-excel.jrxml"
        val params = mutableMapOf<String, Any?>().also {
            rs.general?.toMapParams()?.let(it::putAll)
        }
        val dataSource = JRBeanCollectionDataSource(rs.details)


        return ExportExcel.exportToExcel(jrxmlPath, params, dataSource)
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

    fun exportStockConsumptionExcel(stockDocumentId: UUID): ByteArray {
        val rs = getStockConsumption(stockDocumentId)
        val jrxmlPath = "/jasper-templates/stock-document/stock-consumption-excel.jrxml"
        val params = mutableMapOf<String, Any?>().also {
            rs.general?.toMapParams()?.let(it::putAll)
            it["PURPOSE"] = ""
            it["DEPARTMENT"] = ""
        }
        val dataSource = JRBeanCollectionDataSource(rs.details)

        return ExportExcel.exportToExcel(jrxmlPath, params, dataSource)
    }

    fun exportStockClearanceExcel(stockDocumentId: UUID): ByteArray {
        val rs = getStockClearance(stockDocumentId)
        val jrxmlPath = "/jasper-templates/stock-document/stock-clearance-excel.jrxml"
        val params = mutableMapOf<String, Any?>().also {
            rs.general?.toMapParams()?.let(it::putAll)
        }
        val dataSource = JRBeanCollectionDataSource(rs.details)

        return ExportExcel.exportToExcel(jrxmlPath, params, dataSource)
    }

    fun exportStockDisposalExcel(stockDocumentId: UUID): ByteArray {
        val rs = getStockDisposal(stockDocumentId)
        val jrxmlPath = "/jasper-templates/stock-document/stock-disposal-excel.jrxml"
        val params = mutableMapOf<String, Any?>().also {
            rs.general?.toMapParams()?.let(it::putAll)
        }
        val dataSource = JRBeanCollectionDataSource(rs.details)

        return ExportExcel.exportToExcel(jrxmlPath, params, dataSource)
    }

    fun exportStockForecastExcel(stockDocumentId: UUID): ByteArray {
        val rs = getStockForecast(stockDocumentId)
        val jrxmlPath = "/jasper-templates/stock-document/stock-forecast-excel.jrxml"
        val params = mutableMapOf<String, Any?>().also {
            rs.general?.toMapParams()?.let(it::putAll)
        }
        val dataSource = JRBeanCollectionDataSource(rs.details)

        return ExportExcel.exportToExcel(jrxmlPath, params, dataSource)
    }

    fun exportStockTransferExcel(stockDocumentId: UUID): ByteArray {
        val rs = getStockTransfer(stockDocumentId)
        val jrxmlPath = "/jasper-templates/stock-document/stock-transfer-excel.jrxml"
        val params = mutableMapOf<String, Any?>().also {
            rs.general?.toMapParams()?.let(it::putAll)
            it["PURPOSE"] = ""
            it["DEPARTMENT"] = ""
        }
        val dataSource = JRBeanCollectionDataSource(rs.details)

        return ExportExcel.exportToExcel(jrxmlPath, params, dataSource)
    }

    fun exportStockPresFee(stockDocumentId: UUID): ByteArray {
        val rs = getStockPresFee(stockDocumentId)

        ReportUtils.checkReportDataNotEmpty(ReportType.STOCK_PRES_FEE, rs.details)

        val jrxmlPath = javaClass.getResourceAsStream("/jasper-templates/stock-document/stock-pres-fee.jrxml")

        val jasperReport = JasperCompileManager.compileReport(jrxmlPath)

        val params = mutableMapOf<String, Any?>().apply {
            this["PAYMENT_STRING"] =
                NumberToVietnamese.readNumber(rs.general?.payment?.toLong() ?: 0)

            putAll(rs.general?.toMapParams() ?: emptyMap())
            putAll(categoryReportService.headerParams())
            this["PATIENT_AGE"] = rs.general?.patientAge?.toString() ?: ""
        }

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)
        val dataSource = JRBeanCollectionDataSource(rs.details)
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params + getEmployee(), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun exportStockPres(stockDocumentId: UUID): ByteArray {
        val rs = getStockPres(stockDocumentId)

        ReportUtils.checkReportDataNotEmpty(ReportType.STOCK_PRES, rs.details)

        val jrxmlPath = javaClass.getResourceAsStream("/jasper-templates/stock-document/stock-pres.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxmlPath)

        val params = mutableMapOf<String, Any?>().apply {
            this["TOTAL_FINAL_PAYMENT_STRING"] =
                NumberToVietnamese.readNumber(rs.general?.totalFinalPayment?.toLong() ?: 0)

            putAll(rs.general?.toMapParams() ?: emptyMap())
            putAll(categoryReportService.headerParams())
        }

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val dataSource = JRBeanCollectionDataSource(rs.details)
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params + getEmployee(), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun exportStockPresMerge(stockDocumentIds: List<UUID>): ByteArray {
        val rs = getStockPres(stockDocumentIds.first())

        ReportUtils.checkReportDataNotEmpty(ReportType.STOCK_PRES, rs.details)

        val jrxmlPath = "/jasper-templates/stock-document/stock-pres.jrxml"
        val jasperReport = JasperCompileManager.compileReport(jrxmlPath)

        val params = mutableMapOf<String, Any?>().apply {
            this["TOTAL_FINAL_PAYMENT_STRING"] =
                NumberToVietnamese.readNumber(rs.general?.totalFinalPayment?.toLong() ?: 0)

            putAll(rs.general?.toMapParams() ?: emptyMap())
            putAll(categoryReportService.headerParams())
        }

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val dataSource = JRBeanCollectionDataSource(rs.details)
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    private fun getEmployee(): MutableMap<String, Any?> {
        return categoryReportService.findEmployeeById()
    }
}