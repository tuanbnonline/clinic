package vn.vietlife.outpatientservice.business.medicaldocument.payload.response

import vn.vietlife.outpatientservice.business.medicaldocument.entity.MedicalDocument
import java.time.LocalDate
import java.util.*

class MedicalDocumentSearchResponse(
    val id: UUID,
    val registerId: UUID,
    val registerCode: String?,
    val patientId: UUID,
    val pid: String?,
    val patientName: String?,
    val specialtyName: String?,
    val outpatientFromDate: LocalDate?,
    val outpatientToDate: LocalDate?,
) {
    constructor(medicalDocument: MedicalDocument) : this(
        id = medicalDocument.id!!,
        registerId = medicalDocument.registerId!!,
        registerCode = medicalDocument.registerCode,
        patientId = medicalDocument.patientId!!,
        pid = medicalDocument.pid,
        patientName = medicalDocument.patientName,
        specialtyName = medicalDocument.specialtyName,
        outpatientFromDate = medicalDocument.outpatientFromDate,
        outpatientToDate = medicalDocument.outpatientToDate,
    )
}