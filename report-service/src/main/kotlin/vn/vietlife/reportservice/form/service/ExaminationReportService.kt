package vn.vietlife.reportservice.form.service

import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.repository.ExaminationReportRepository
import vn.vietlife.utils.mapper.toMapParams


@Service
class ExaminationReportService(
    private val examinationReportRepository: ExaminationReportRepository
) {
    fun registerOrder(registerOrderNumber: String): ByteArray {
        val jrxml = this::class.java.getResourceAsStream("/jasper-templates/register-order.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)

        val params = examinationReportRepository
            .findRegisterOrderInfo(registerOrderNumber)
            .toMapParams()
            .toMutableMap()

        val services = examinationReportRepository
            .findRegisterOrderServices(registerOrderNumber)
            .map { it.toMapParams(false) }
        val dataSource = JRBeanCollectionDataSource(services)

        params["LOGO"] = javaClass.getResourceAsStream("/assets/logo-vietlife-clinic.png")

        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }
}