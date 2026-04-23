package vn.vietlife.outpatientservice.business.medicaldocument.payload.request

class MedicalDocumentSearchRequest(
    val registerCode: String?,
    val pid: String?,
    val patientName: String?,
) {
}