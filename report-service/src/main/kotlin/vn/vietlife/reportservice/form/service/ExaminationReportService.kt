package vn.vietlife.reportservice.form.service

import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.repository.ExaminationReportRepository
import vn.vietlife.utils.mapper.toMap

@Service
class ExaminationReportService(
    private val examinationReportRepository: ExaminationReportRepository
) {
    fun registerOrder(registerOrderNumber: String): ByteArray {
        val jrxml = this::class.java.getResourceAsStream("/jasper-templates/prescription.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)

        val items: List<Map<String, Any?>> = listOf(
            mapOf("categoryName" to "Huyết học", "serviceCode" to "HH001", "testName" to "Công thức máu", "note" to ""),
            mapOf(
                "categoryName" to "Huyết học",
                "serviceCode" to "HH010",
                "testName" to "Định nhóm máu",
                "note" to "ABO"
            ),
            mapOf("categoryName" to "Sinh hóa", "serviceCode" to "SH002", "testName" to "Glucose máu", "note" to "")
        )
        val dataSource = JRBeanCollectionDataSource(items)

        val params = examinationReportRepository.findRegisterOrderInfo(registerOrderNumber).toMap()

        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }
}