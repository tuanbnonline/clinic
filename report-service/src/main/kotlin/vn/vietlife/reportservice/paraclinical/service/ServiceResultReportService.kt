package vn.vietlife.reportservice.paraclinical.service

import net.sf.jasperreports.engine.JREmptyDataSource
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.FILE_PUBLIC_PREFIX
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.reportservice.form.service.CategoryReportService
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.ServiceResultFunctionTestData
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.ServiceResultRadiologyData
import vn.vietlife.reportservice.paraclinical.repository.ServiceResultRepository
import vn.vietlife.reportservice.utils.CodeGenerator
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.FileClient
import vn.vietlife.utils.mapper.toMapParams
import java.util.*

@Service
class ServiceResultReportService(
    private val serviceResultRepository: ServiceResultRepository,
    private val categoryReportService: CategoryReportService,
    private val fileClient: FileClient,
    private val requestUtils: RequestUtils,
    @param:Value("\${barcode.report.url}")
    private val barcodeReportUrl: String,
) {

    private fun getResultFunctionTest(serviceResultFunctionTestId: UUID): ServiceResultFunctionTestData {
        val rs = serviceResultRepository.getServiceResultFunctionTest(serviceResultFunctionTestId)
        val attachments = fileClient.getByObjectIdAndObjectType(
            serviceResultFunctionTestId,
            ObjectType.SERVICE_RESULT_FUNCTION_TEST
        ).run {
            if (status == HttpStatus.OK.value()) {
                data
            } else {
                throw FeignException("GetAttachmentError", "Không thể tải tệp đính kèm")
            }
        }
        return ServiceResultFunctionTestData(
            data = rs,
            attachments = attachments
        )
    }

    fun exportPdfResultFunctionTest(serviceResultFunctionTestId: UUID): ByteArray {
        val jrxml = javaClass.getResourceAsStream("/jasper-templates/service-result/service-result-function-test.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val rs = getResultFunctionTest(serviceResultFunctionTestId)

        val params = mutableMapOf<String, Any?>().also {
            it.putAll(categoryReportService.site())
            rs.data?.toMapParams()?.let { it1 -> it.putAll(it1) }
            it["PATH_PREFIX"] = "${requestUtils.host}${FILE_PUBLIC_PREFIX}"

        }
        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)
        val jasperPrint = JasperFillManager.fillReport(jasperReport, params + getEmployee(), JREmptyDataSource())
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }


    private fun getResultRadiology(resultRadiologyId: UUID): ServiceResultRadiologyData {
        val rs = serviceResultRepository.getServiceResultRadiology(resultRadiologyId)
        val attachments = fileClient.getByObjectIdAndObjectType(
            resultRadiologyId,
            ObjectType.SERVICE_RESULT_RADIOLOGY
        ).run {
            if (status == HttpStatus.OK.value()) {
                data
            } else {
                throw FeignException("GetAttachmentError", "Không thể tải tệp đính kèm")
            }
        }
        return ServiceResultRadiologyData(
            data = rs,
            attachments = attachments
        )
    }

    fun exportPdfResultRadiology(resultRadiologyId: UUID): ByteArray {
        val jrxml = javaClass.getResourceAsStream("/jasper-templates/service-result/service-result-radiology.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jrxml)
        val rs = getResultRadiology(resultRadiologyId)

        val dataSource = JRBeanCollectionDataSource(rs.attachments)

        val params = mutableMapOf<String, Any?>().also {
            it.putAll(categoryReportService.site())
            rs.data?.toMapParams()?.let { it1 -> it.putAll(it1) }
            it["PATH_PREFIX"] = "${requestUtils.host}${FILE_PUBLIC_PREFIX}"
        }

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, params + getEmployee(), dataSource)
        return JasperExportManager.exportReportToPdf(jasperPrint)

    }

    private fun getEmployee(): MutableMap<String, Any?> {
        return categoryReportService.findEmployeeById()
    }

}