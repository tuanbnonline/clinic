package vn.vietlife.outpatientservice.business.medicaldocument.payload.request

import vn.vietlife.core.constant.outpatient.MedicalDocumentStatus

class MedicalDocumentSearchRequest(
    val registerCode: String?,
    val pid: String?,
    val patientName: String?,
    val status: MedicalDocumentStatus?,
) {
}