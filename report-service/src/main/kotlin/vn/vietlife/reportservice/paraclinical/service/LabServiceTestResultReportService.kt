package vn.vietlife.reportservice.paraclinical.service

import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.form.service.CategoryReportService
import vn.vietlife.reportservice.paraclinical.repository.LabJdbcClient
import vn.vietlife.reportservice.utils.CodeGenerator
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.mapper.toMapParams
import java.time.Instant
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

@Service
class LabTestResultReportService(
    val labJdbcClient: LabJdbcClient,
    val modelMapper: ModelMapper,
    val requestUtils: RequestUtils,
    val categoryReportService: CategoryReportService,
    @param:Value("\${barcode.report.url}")
    private val barcodeReportUrl: String,
) {

    fun exportPdfRoutineTestResultByResultHeaderId(resultHeaderId: UUID): ResponseEntity<ByteArray> {
        val resultHeaderPrint = labJdbcClient.findPrintResultHeaderByResultHeaderId(resultHeaderId).orElseThrow {
            NotFoundException("resultHeaderFound", "No results header found with id $resultHeaderId")
        }
        val resultHeaderParams = resultHeaderPrint.toMapParams(truncateToMinute = true).toMutableMap()
        resultHeaderParams["LOGO"] = categoryReportService.getLogo()

//        val format = DateTimeFormatter.ofPattern("HH'h'mm 'ngày' dd 'tháng' MM 'năm' yyyy")
        val format = DateTimeFormatter.ofPattern("'ngày' dd 'tháng' MM 'năm' yyyy")
        resultHeaderParams["SIGNED_AT_SUMMARY"] = resultHeaderPrint.signedAt?.format(format)
        resultHeaderParams["REPORTED_AT_SUMMARY"] = resultHeaderPrint.reportedAt?.format(format)

        resultHeaderParams["PRINTER_NAME"] = labJdbcClient.findFullNameByEmployeeId(requestUtils.getEmployeeId()!!)
        val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
        resultHeaderParams["PRINTED_AT"] = LocalDateTime.now().format(dateTimeFormatter)


        val routine = listOf(
            ServiceGroupCode.XNHH.name,
            ServiceGroupCode.XNNT.name,
            ServiceGroupCode.XNSH.name,
            ServiceGroupCode.XNMD.name,
            ServiceGroupCode.XNDN.name
        )

        var detail: Any? = null
        when (resultHeaderPrint.serviceGroupCode!!) {
            in routine -> {
                detail = labJdbcClient.findAllRoutineServiceTestResultAllByResultHeaderId(resultHeaderId)
                    .map { it.toMapParams(false) }
            }

            ServiceGroupCode.XNTBH.name -> {
                resultHeaderParams.putAll(
                    labJdbcClient.findAllTBHServiceTestResultAllByResultHeaderId(resultHeaderId)
                )
            }

            ServiceGroupCode.XNGPB.name -> {
                resultHeaderParams.putAll(
                    labJdbcClient.findAllGPBServiceTestResultAllByResultHeaderId(resultHeaderId)
                )
            }
        }

        val fileReportName = when (resultHeaderPrint.serviceGroupCode!!) {
            ServiceGroupCode.XNTBH.name -> "phieu_kq_xn_tbh.jrxml"
            ServiceGroupCode.XNGPB.name -> "phieu_kq_xn_gpb.jrxml"
            ServiceGroupCode.XNDN.name -> "phieu_kq_xn_dn.jrxml"
            in routine -> "phieu_kq_xn_routine.jrxml"
            else -> throw OperationException(
                "report.ServiceGroupCode.notSupported",
                "report for ${resultHeaderPrint.serviceGroupCode} not supported"
            )
        }
        val jasperTemplate =
            this::class.java.getResourceAsStream("/jasper-templates/service-result/lab/$fileReportName")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)


        val dataSource = JRBeanCollectionDataSource(detail as Collection<*>?)

        CodeGenerator.generateQrAndBarcode(resultHeaderParams, barcodeReportUrl)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, resultHeaderParams + getEmployee(), dataSource)
        var fileName = resultHeaderPrint.patientFullNameUnaccent?.replace(" ", "-")
        fileName = "${fileName}-${resultHeaderPrint.patientDateOfBirth?.year}-${resultHeaderPrint.sid}.pdf"
        return JasperExportManager.exportReportToPdf(jasperPrint).toPdfResponse(fileName)
    }

    private fun getEmployee(): MutableMap<String, Any?> {
        return categoryReportService.findEmployeeById()
    }
}