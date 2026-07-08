package vn.vietlife.reportservice.form.service

import org.springframework.transaction.annotation.Transactional
import com.fasterxml.jackson.databind.ObjectMapper
import net.sf.jasperreports.engine.JREmptyDataSource
import net.sf.jasperreports.engine.JasperCompileManager
import net.sf.jasperreports.engine.JasperFillManager
import net.sf.jasperreports.engine.JasperPrint
import net.sf.jasperreports.engine.export.ooxml.JRDocxExporter
import net.sf.jasperreports.export.SimpleDocxReportConfiguration
import net.sf.jasperreports.export.SimpleExporterInput
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput
import net.sf.jasperreports.pdf.JRPdfExporter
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
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class MedicalDocumentReportService(
    private val medicalDocumentReportRepository: MedicalDocumentReportRepository,
    private val objectMapper: ObjectMapper,
) {
    //Bệnh án ngoại trú
    fun medicalDocumentGeneral(medicalDocumentId: UUID, format: FormatType): ByteArray {
        val jasperTemplateGeneral = this::class.java.getResourceAsStream("/jasper-templates/medical-document/medical-document.jrxml")
        val jasperReportGeneral = JasperCompileManager.compileReport(jasperTemplateGeneral)

        val jasperTemplateConclude = this::class.java.getResourceAsStream("/jasper-templates/medical-document/medical-document-conclude.jrxml")
        val jasperReportConclude = JasperCompileManager.compileReport(jasperTemplateConclude)

        val medicalDocument =
            medicalDocumentReportRepository.findMedicalDocumentGeneral(medicalDocumentId)?.toMapParams()?.toMutableMap() ?: mutableMapOf()

        val vitalSign = objectMapper.readTree(medicalDocument["VITAL_SIGN"]?.toString() ?: "{}").toMapParams(true)

        if (medicalDocument.isEmpty()) {
            throw ReportExceptionNoDataException(
                Messages.ERROR_NO_DATA_CODE, "${Messages.ERROR_NO_DATA}${Messages.SPACE}${ReportType.MEDICAL_DOCUMENT}"
            )
        }

        val jasperPrint = JasperFillManager.fillReport(jasperReportGeneral, medicalDocument + vitalSign, JREmptyDataSource())
        val jasperPrintConclude = JasperFillManager.fillReport(jasperReportConclude, medicalDocument, JREmptyDataSource())

        return when (format) {
            FormatType.PDF -> exportPdf(listOf(jasperPrint, jasperPrintConclude))
            FormatType.WORD -> exportWord(listOf(jasperPrint, jasperPrintConclude))
            FormatType.EXCEL -> ByteArray(1)
        }
    }

    fun exportPdf(jasperPrints: List<JasperPrint>): ByteArray {
        val outputStream = ByteArrayOutputStream()

        val exporter = JRPdfExporter().apply {
            setExporterInput(SimpleExporterInput.getInstance(jasperPrints))
            setExporterOutput(SimpleOutputStreamExporterOutput(outputStream))
        }

        exporter.exportReport()

        return outputStream.toByteArray()
    }

    fun exportWord(jasperPrints: List<JasperPrint>): ByteArray {
        val outputStream = ByteArrayOutputStream()

        val exporter = JRDocxExporter().apply {
            setExporterInput(SimpleExporterInput.getInstance(jasperPrints))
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