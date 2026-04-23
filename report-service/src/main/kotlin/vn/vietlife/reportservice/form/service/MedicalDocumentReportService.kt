package vn.vietlife.reportservice.form.service

import com.fasterxml.jackson.databind.ObjectMapper
import net.sf.jasperreports.engine.*
import net.sf.jasperreports.engine.export.ooxml.JRDocxExporter
import net.sf.jasperreports.export.SimpleDocxReportConfiguration
import net.sf.jasperreports.export.SimpleExporterInput
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.constant.FormatType
import vn.vietlife.reportservice.constant.Messages
import vn.vietlife.reportservice.constant.ReportType
import vn.vietlife.reportservice.exception.ReportExceptionNoDataException
import vn.vietlife.reportservice.form.repository.MedicalDocumentReportRepository
import vn.vietlife.utils.mapper.toMapParams
import java.io.ByteArrayOutputStream
import java.util.*

@Service
class MedicalDocumentReportService(
    private val medicalDocumentReportRepository: MedicalDocumentReportRepository,
    private val objectMapper: ObjectMapper,
) {
    //Bệnh án ngoại trú
    fun medicalDocumentGeneral(medicalDocumentId: UUID, format: FormatType): ByteArray {
        val jasperTemplate = this::class.java.getResourceAsStream("/jasper-templates/medical-document.jrxml")
        val jasperReport = JasperCompileManager.compileReport(jasperTemplate)

        val medicalDocument =
            medicalDocumentReportRepository.findMedicalDocumentGeneral(medicalDocumentId)?.toMapParams()?.toMutableMap() ?: mutableMapOf()

        val vitalSign = objectMapper.readTree(medicalDocument["VITAL_SIGN"]?.toString() ?: "{}").toMapParams(true)

        if (medicalDocument.isEmpty()) {
            throw ReportExceptionNoDataException(
                Messages.ERROR_NO_DATA_CODE, "${Messages.ERROR_NO_DATA}${Messages.SPACE}${ReportType.MEDICAL_DOCUMENT}"
            )
        }

        val jasperPrint = JasperFillManager.fillReport(jasperReport, medicalDocument + vitalSign, JREmptyDataSource())

        return when (format) {
            FormatType.PDF -> exportPdf(jasperPrint)
            FormatType.WORD -> exportWord(jasperPrint)
            FormatType.EXCEL -> ByteArray(1)
        }
    }

    fun exportPdf(jasperPrint: JasperPrint) = JasperExportManager.exportReportToPdf(jasperPrint)

    fun exportWord(jasperPrint: JasperPrint): ByteArray {
        val outputStream = ByteArrayOutputStream()

        val exporter = JRDocxExporter().apply {
            setExporterInput(SimpleExporterInput(jasperPrint))
            setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))

            setConfiguration(SimpleDocxReportConfiguration().apply {
                isFlexibleRowHeight = true
                isFramesAsNestedTables = true
            })
        }

        exporter.exportReport()

        return outputStream.toByteArray()
    }
}