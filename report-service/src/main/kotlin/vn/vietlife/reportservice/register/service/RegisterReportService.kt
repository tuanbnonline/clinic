package vn.vietlife.reportservice.register.service

import jakarta.transaction.Transactional
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.service.CategoryReportService
import vn.vietlife.reportservice.register.dto.dataobject.RegisterJasperObject
import vn.vietlife.reportservice.register.repository.RegisterReportRepository
import vn.vietlife.utils.mapper.toMapParams
import java.util.*

@Service
@Transactional
class RegisterReportService(
    private val registerReportRepository: RegisterReportRepository,
    private val categoryReportService: CategoryReportService,

    ) {
    private fun getRegister(registerId: UUID): RegisterJasperObject {
        return RegisterJasperObject(
            general = registerReportRepository.getRegisterGeneral(registerId),
            details = registerReportRepository.getRegisterServices(registerId)
        )
    }

    fun exportRegisterPdf(registerId: UUID): ByteArray {
        val rs = getRegister(registerId)
        val jrxml = javaClass.getResourceAsStream("/jasper-templates/register/register.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val site = categoryReportService.site()
        val params = (rs.general?.toMapParams() ?: mapOf()) + site
        val dataSource = JRBeanCollectionDataSource(rs.details)
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }
}