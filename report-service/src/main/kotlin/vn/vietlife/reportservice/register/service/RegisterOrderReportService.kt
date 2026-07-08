package vn.vietlife.reportservice.register.service

import org.springframework.transaction.annotation.Transactional
import net.sf.jasperreports.engine.JREmptyDataSource
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.reportservice.form.service.CategoryReportService
import vn.vietlife.reportservice.register.repository.RegisterOrderReportJDBCClient
import vn.vietlife.reportservice.utils.CodeGenerator
import java.util.*

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class RegisterOrderReportService(
    private val registerOrderReportJDBCClient: RegisterOrderReportJDBCClient,
    private val categoryReportService: CategoryReportService,
    @param:Value("\${barcode.report.url}")
    private val barcodeReportUrl: String,

    ) {

    fun exportLabRegisterOrderPdf(registerId: UUID, registerOrderIds: List<UUID>): ByteArray {
        val first =
            registerOrderReportJDBCClient.findRegisterOrderInfo(registerId, ServiceType.XN.name, registerOrderIds)
                .firstOrNull()
        val details =
            registerOrderReportJDBCClient.findRegisterOrderServices(registerId, ServiceType.XN.name, registerOrderIds)
        val jrxml = javaClass.getResourceAsStream("/jasper-templates/phieu-dv-xn-tong-hop.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val site = categoryReportService.headerParams()
        val params: MutableMap<String, Any?> = ((first ?: mapOf()) + site).toMutableMap()
        params["DETAIL"] = JRBeanCollectionDataSource(details)
        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params + getEmployee(), JREmptyDataSource())
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    private fun getEmployee(): MutableMap<String, Any?> {
        return categoryReportService.findEmployeeById()
    }
}