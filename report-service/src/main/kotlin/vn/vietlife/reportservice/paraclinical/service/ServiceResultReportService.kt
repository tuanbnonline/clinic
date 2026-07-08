package vn.vietlife.reportservice.paraclinical.service

import org.springframework.transaction.annotation.Transactional
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.JasperPrint
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.FILE_PUBLIC_PREFIX
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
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
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class ServiceResultReportService(
    private val serviceResultRepository: ServiceResultRepository,
    private val categoryReportService: CategoryReportService,
    private val fileClient: FileClient,
    private val requestUtils: RequestUtils,
    @param:Value("\${barcode.report.url}")
    private val barcodeReportUrl: String,
) {
    private val functionTestReport by lazy {
        val stream = javaClass.getResourceAsStream(
            "/jasper-templates/service-result/service-result-function-test.jrxml"
        ) ?: throw IllegalStateException("Không tìm thấy file JRXML")

        JasperCompileManager.compileReport(stream)
    }

//    private fun buildFunctionTestPrint(
//        serviceResultFunctionTestId: UUID
//    ): JasperPrint {
//        val rs = getResultFunctionTest(serviceResultFunctionTestId)
//
//        val params = mutableMapOf<String, Any?>().apply {
//            putAll(categoryReportService.headerParams())
//            rs.data?.toMapParams()?.let { putAll(it) }
//            putAll(getEmployee())
//            put("PATH_PREFIX", "${requestUtils.host}${FILE_PUBLIC_PREFIX}")
//        }
//
//        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)
//        return JasperFillManager.fillReport(
//            functionTestReport,
//            params,
//            JREmptyDataSource()
//        )
//    }

    private fun buildFunctionTestPrint(
        serviceResultFunctionTestId: UUID
    ): JasperPrint {

        val jrxml =
            javaClass.getResourceAsStream(
                "/jasper-templates/service-result/service-result-function-test.jrxml"
            )

        val jasperReport =
            JasperCompileManager.compileReport(jrxml)

        val rs = getResultFunctionTest(serviceResultFunctionTestId)

        val params = mutableMapOf<String, Any?>().apply {
            putAll(categoryReportService.headerParams())
            rs.data?.toMapParams()?.let { putAll(it) }
            putAll(getEmployee())
            put("PATH_PREFIX", "${requestUtils.host}${FILE_PUBLIC_PREFIX}")
        }

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val dataSource =
            JRBeanCollectionDataSource(rs.attachments)

        return JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )
    }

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
        val jasperPrint = buildFunctionTestPrint(serviceResultFunctionTestId)
        return JasperExportManager.exportReportToPdf(jasperPrint)
    }

    fun exportPdfResultFunctionTests(
        serviceResultFunctionTestIds: List<UUID>
    ): ByteArray {
        if (serviceResultFunctionTestIds.isEmpty()) {
            return ByteArray(0)
        }
        var mergedPrint: JasperPrint? = null

        serviceResultFunctionTestIds.forEach { id ->
            val print = buildFunctionTestPrint(id)

            if (mergedPrint == null) {
                mergedPrint = print
            } else {
                mergedPrint!!.pages.addAll(print.pages)
            }
        }

        if (mergedPrint == null) {
            return ByteArray(0)
        }

        return JasperExportManager.exportReportToPdf(mergedPrint)
    }

    fun exportPdfResultFunctionTestsByRegisterId(
        registerId: UUID,
    ): ByteArray {

        val serviceResultFunctionTestIds = serviceResultRepository.getFunctionTestIdByRegisterId(
            registerId,
            status = null,
            registerServiceStatus = RegisterServiceStatus.EXECUTED,
        )
        return exportPdfResultFunctionTests(serviceResultFunctionTestIds)
    }

    private fun getFunctionTestIdByResultHeaderId(resultHeaderId: UUID): UUID? {
        return serviceResultRepository.getFunctionTestIdByResultHeaderId(resultHeaderId)
    }

    fun exportPdfResultFunctionTestByResultHeaderId(resultHeaderId: UUID): ByteArray {
        return getFunctionTestIdByResultHeaderId(resultHeaderId)?.let {
            exportPdfResultFunctionTest(it)
        } ?: byteArrayOf()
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

    private fun buildRadiologyPrint(
        resultRadiologyId: UUID
    ): JasperPrint {

        val jrxml =
            javaClass.getResourceAsStream(
                "/jasper-templates/service-result/service-result-radiology.jrxml"
            )

        val jasperReport =
            JasperCompileManager.compileReport(jrxml)

        val rs = getResultRadiology(resultRadiologyId)

        val params = mutableMapOf<String, Any?>().apply {
            putAll(categoryReportService.headerParams())
            rs.data?.toMapParams()?.let { putAll(it) }
            putAll(getEmployee())
            put("PATH_PREFIX", "${requestUtils.host}${FILE_PUBLIC_PREFIX}")
        }

        CodeGenerator.generateQrAndBarcode(params, barcodeReportUrl)

        val dataSource =
            JRBeanCollectionDataSource(rs.attachments)

        return JasperFillManager.fillReport(
            jasperReport,
            params,
            dataSource
        )
    }

    fun exportPdfResultRadiology(resultRadiologyId: UUID): ByteArray {
        val jasperPrint =
            buildRadiologyPrint(resultRadiologyId)

        return JasperExportManager
            .exportReportToPdf(jasperPrint)

    }

    fun exportPdfResultRadiology(
        resultRadiologyIds: List<UUID>
    ): ByteArray {
        if (resultRadiologyIds.isEmpty()) {
            return ByteArray(0)
        }
        var mergedPrint: JasperPrint? = null

        resultRadiologyIds.forEach { id ->
            val print = buildRadiologyPrint(id)

            if (mergedPrint == null) {
                mergedPrint = print
            } else {
                mergedPrint!!.pages.addAll(print.pages)
            }
        }

        return JasperExportManager
            .exportReportToPdf(mergedPrint!!)
    }

    private fun getResultRadiologyIdByResultHeaderId(resultHeaderId: UUID): UUID? {
        return serviceResultRepository.getResultRadiologyIdByResultHeaderId(resultHeaderId)
    }

    fun exportPdfResultRadiologyByResultHeader(resultHeaderId: UUID): ByteArray {
        return getResultRadiologyIdByResultHeaderId(resultHeaderId)?.let {
            exportPdfResultRadiology(it)
        } ?: byteArrayOf()
    }

    fun exportPdfResultRadiologyByRegisterId(
        registerId: UUID
    ): ByteArray {
        val resultRadiologyIds = serviceResultRepository.getResultRadiologyIdsByRegisterIdAndStatus(
            registerId,
            status = null,
            registerServiceStatus = RegisterServiceStatus.EXECUTED
        )

        return exportPdfResultRadiology(resultRadiologyIds)

    }

    private fun getEmployee(): MutableMap<String, Any?> {
        return categoryReportService.findEmployeeById()
    }

}