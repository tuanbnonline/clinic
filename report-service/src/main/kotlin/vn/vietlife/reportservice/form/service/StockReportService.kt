package vn.vietlife.reportservice.form.service

import jakarta.transaction.Transactional
import net.sf.jasperreports.engine.JREmptyDataSource
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.repository.StockReportRepository

@Service
@Transactional
class StockReportService(
    private val stockReportRepository: StockReportRepository,
    private val categoryReportService: CategoryReportService,
) {
    fun getReportParam() {

    }


    fun exportJasperPdf(): ByteArray {
        val jrxml = javaClass.getResourceAsStream("/jasper-templates/stock-document/stock-disposal.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val params = mutableMapOf<String, Any?>().also {
            it.putAll(categoryReportService.site())

        }
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, JREmptyDataSource())
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }
}