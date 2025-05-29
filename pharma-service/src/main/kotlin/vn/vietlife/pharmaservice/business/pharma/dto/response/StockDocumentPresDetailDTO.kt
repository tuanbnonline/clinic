package vn.vietlife.pharmaservice.business.pharma.dto.response

import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentPatientProjection
import java.time.LocalDate

data class StockDocumentPresDetailDTO(
    //Pres
    var id: Long? = null,
    var psdId: Long? = null,
    var prescriptionId: Long? = null,
    var doctorId: Long? = null,
    var registerId: Long? = null,
    var patientId: Long? = null,

    //PatientInfo
    var presCode: String? = null,
    var pid: String? = null,
    var type: String? = null,
    var patientName: String? = null,
    var patientDob: LocalDate? = null,
    var approverId: Long? = null,
    var approverName: String? = null,
    var genderId: Long? = null,
    var genderName: String? = null,
    var patientPhoneNumber: String? = null,
    var patientAdmAddressId: Long? = null,
    var patientAddress: String? = null,
    var patientFullAddress: String? = null,

    //Patients
    var stockDocumentPatients: List<StockDocumentPatientProjection> = emptyList(),
) {
}
