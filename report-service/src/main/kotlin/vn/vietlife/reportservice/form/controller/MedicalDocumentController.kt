package vn.vietlife.reportservice.form.controller

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.constant.FormatType
import vn.vietlife.reportservice.form.payload.toPdfResponse
import vn.vietlife.reportservice.form.service.MedicalDocumentReportService
import java.util.*

@RestController
@RequestMapping("/api/v1/print/medical-documents")
class MedicalDocumentController(
    private val medicalDocumentReportService: MedicalDocumentReportService,
) {
    @PostMapping("general/{medicalDocumentId}/pdf")
    fun exportMedicalDocumentPdf(
        @PathVariable
        medicalDocumentId: UUID
    ) =
        medicalDocumentReportService.medicalDocumentGeneral(medicalDocumentId, FormatType.PDF)
            .toPdfResponse("Bệnh án ngoại trú")

    @PostMapping("general/{medicalDocumentId}/word")
    fun exportMedicalDocumentWord(
        @PathVariable
        medicalDocumentId: UUID
    ) =
        medicalDocumentReportService.medicalDocumentGeneral(medicalDocumentId, FormatType.WORD)
            .toPdfResponse("Bệnh án ngoại trú")
}