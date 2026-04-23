package vn.vietlife.outpatientservice.business.medicaldocument.payload.response

import vn.vietlife.outpatientservice.business.medicaldocument.entity.*

class MedicalDocumentResponse(
    var general: MedicalDocument,
    var orders: List<MedicalDocumentOrder>,
    var prescriptions: List<MedicalDocumentPrescription>,
    var nursingCares: List<MedicalDocumentNursingCare>,
    var consumables: List<MedicalDocumentConsumable>,
) {

}