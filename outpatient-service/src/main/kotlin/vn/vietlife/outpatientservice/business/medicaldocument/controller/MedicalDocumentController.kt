package vn.vietlife.outpatientservice.business.medicaldocument.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.medicaldocument.payload.request.MedicalDocumentSearchRequest
import vn.vietlife.outpatientservice.business.medicaldocument.payload.request.MedicalDocumentSummaryPayload
import vn.vietlife.outpatientservice.business.medicaldocument.service.MedicalDocumentService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/medical-documents")
class MedicalDocumentController(
    val medicalDocumentService: MedicalDocumentService,
) {
    @GetMapping("/search")
    fun search(searchRequest: MedicalDocumentSearchRequest, pageable: Pageable) = BaseResponse(medicalDocumentService.search(searchRequest, pageable))

    @GetMapping("/{patientId}/{registerId}")
    fun getMedicalDocument(
        @PathVariable
        patientId: UUID,
        @PathVariable
        registerId: UUID
    ) = BaseResponse(medicalDocumentService.getMedicalDocument(registerId, patientId))

    @GetMapping("/{medicalDocumentId}")
    fun getMedicalDocument(
        @PathVariable
        medicalDocumentId: UUID
    ) = BaseResponse(medicalDocumentService.getMedicalDocument(medicalDocumentId))

    @GetMapping("/{medicalDocumentId}/summary")
    fun getMedicalDocumentSummary(
        @PathVariable
        medicalDocumentId: UUID,
    ) = BaseResponse(medicalDocumentService.getMedicalDocumentSummary(medicalDocumentId))

    @PutMapping("/{medicalDocumentId}/summary")
    fun updateMedicalDocumentSummary(
        @PathVariable
        medicalDocumentId: UUID,
        @RequestBody
        medicalDocumentSummaryPayload: MedicalDocumentSummaryPayload
    ) = BaseResponse(medicalDocumentService.updateMedicalDocumentSummary(medicalDocumentId, medicalDocumentSummaryPayload))
}