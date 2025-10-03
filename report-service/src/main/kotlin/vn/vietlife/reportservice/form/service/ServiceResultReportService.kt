package vn.vietlife.reportservice.form.service

import net.sf.jasperreports.engine.JREmptyDataSource
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.repository.ServiceResultRepository

@Service
class ServiceResultReportService(
    private val serviceResultRepository: ServiceResultRepository,
    private val categoryReportService: CategoryReportService,
) {
    fun exportPdfResultFunctionTest(): ByteArray {
        val jrxml = javaClass.getResourceAsStream("/jasper-templates/service-result/service-result-function-test.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val params = mutableMapOf<String, Any?>().also {
            it.putAll(categoryReportService.site())

        }
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, JREmptyDataSource())
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun exportPdfResultRadiology(): ByteArray {
        val jrxml = javaClass.getResourceAsStream("/jasper-templates/service-result/service-result-radiology.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val params = mutableMapOf<String, Any?>().also {
            it.putAll(categoryReportService.site())
        }
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, JREmptyDataSource())
        return JasperExportManager.exportReportToPdf(jasperPrint)

    }


}