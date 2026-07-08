package vn.vietlife.reportservice.register.service

import org.springframework.transaction.annotation.Transactional
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.constant.ReportType
import vn.vietlife.reportservice.form.service.CategoryReportService
import vn.vietlife.reportservice.register.dto.dataobject.RegisterJasperObject
import vn.vietlife.reportservice.register.repository.RegisterReportRepository
import vn.vietlife.reportservice.utils.CodeGenerator
import vn.vietlife.reportservice.utils.ReportUtils
import vn.vietlife.utils.mapper.toMapParams
import java.util.*

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class RegisterReportService(
    private val registerReportRepository: RegisterReportRepository,
    private val categoryReportService: CategoryReportService,
    @param:Value("\${barcode.report.url}")
    private val barcodeReportUrl: String,

    ) {
    private fun getRegister(registerId: UUID): RegisterJasperObject {
        return RegisterJasperObject(
            general = registerReportRepository.getRegisterGeneral(registerId),
            details = registerReportRepository.getRegisterServices(registerId)
        )
    }

    fun exportRegisterPdf(registerId: UUID): ByteArray {
        val rs = getRegister(registerId)
        ReportUtils.checkReportDataNotEmpty(ReportType.REGISTER, rs.details)
        val jrxml = javaClass.getResourceAsStream("/jasper-templates/register/register.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val site = categoryReportService.headerParams()
        val params: MutableMap<String, Any?> = ((rs.general?.toMapParams() ?: mapOf()) + site).toMutableMap()
        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)
        val dataSource = JRBeanCollectionDataSource(rs.details)
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params + getEmployee(), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    private fun getEmployee(): MutableMap<String, Any?> {
        return categoryReportService.findEmployeeById()
    }
}