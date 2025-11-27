package vn.vietlife.reportservice.paraclinical.service

import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperExportManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource
import org.modelmapper.ModelMapper
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.paraclinical.repository.LabJdbcClient
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.mapper.toMapParams
import java.time.format.DateTimeFormatter
import java.util.UUID

@Service
class LabTestResultReportService(
    val labJdbcClient: LabJdbcClient,
    val modelMapper: ModelMapper
) {

    fun exportPdfRoutineTestResultByResultHeaderId(resultHeaderId: UUID): ResponseEntity<ByteArray> {
        val resultHeaderPrint = labJdbcClient.findPrintResultHeaderByResultHeaderId(resultHeaderId).orElseThrow {
            NotFoundException("resultHeaderFound", "No results header found with id $resultHeaderId")
        }
        val resultHeaderParams = resultHeaderPrint.toMapParams(truncateToMinute = true).toMutableMap()
        resultHeaderParams["LOGO"] = javaClass.getResourceAsStream("/assets/logo-vietlife-clinic.png")

        val format = DateTimeFormatter.ofPattern("HH'h'mm 'ngày' dd 'tháng' MM 'năm' yyyy")
        resultHeaderParams["SIGNED_AT_SUMMARY"] = resultHeaderPrint.signedAt?.format(format)
        resultHeaderParams["REPORTED_AT_SUMMARY"] = resultHeaderPrint.reportedAt?.format(format)

        val serviceParameterTestResults =
            labJdbcClient.findAllRoutineServiceTestResultAllByResultHeaderId(resultHeaderId)
                .map {
                    it.toMapParams(false)
                }
        val jasperTemplate =
            this::class.java.getResourceAsStream("/jasper-templates/service-result/lab/phieu_kq_xn_routine.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)


        val dataSource = JRBeanCollectionDataSource(serviceParameterTestResults)

        val jasperPrint = JasperFillManager.fillReport(jasperReport, resultHeaderParams, dataSource)
        var fileName = resultHeaderPrint.patientFullNameUnaccent?.replace(" ", "-")
        fileName = "${fileName}-${resultHeaderPrint.patientDateOfBirth?.year}-${resultHeaderPrint.sid}.pdf"
        return JasperExportManager.exportReportToPdf(jasperPrint).toPdfResponse(fileName)
    }
}