package vn.vietlife.outpatientservice.business.medicaldocument.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.medicaldocument.payload.request.MedicalDocumentSummaryRequest
import vn.vietlife.outpatientservice.business.medicaldocument.service.MedicalDocumentService
import java.util.*

@RestController
@RequestMapping("/medical-document")
class MedicalDocumentController(
    val medicalDocumentService: MedicalDocumentService,
) {
    @GetMapping("/{patientId}/{registerId}")
    fun getMedicalDocument(
        @PathVariable
        patientId: UUID,
        @PathVariable
        registerId: UUID
    ) = medicalDocumentService.getMedicalDocument(registerId, patientId)

    @GetMapping("/{medicalDocumentId}")
    fun getMedicalDocument(
        @PathVariable
        medicalDocumentId: UUID
    ) = medicalDocumentService.getMedicalDocument(medicalDocumentId)

    @PutMapping("/{medicalDocumentId}/summary")
    fun updateMedicalDocumentSummary(
        @PathVariable
        medicalDocumentId: UUID,
        @RequestBody
        medicalDocumentSummaryRequest: MedicalDocumentSummaryRequest
    ) = medicalDocumentService.updateMedicalDocumentSummary(medicalDocumentId, medicalDocumentSummaryRequest)
}