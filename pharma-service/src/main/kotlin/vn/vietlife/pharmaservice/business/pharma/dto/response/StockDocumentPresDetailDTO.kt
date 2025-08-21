package vn.vietlife.pharmaservice.business.pharma.dto.response

import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentPatientProjection
import java.time.LocalDate
import java.util.*

data class StockDocumentPresDetailDTO(
    //Pres
    var id: UUID? = null,
    var psdId: UUID? = null,
    var prescriptionId: UUID? = null,
    var doctorId: UUID? = null,
    var registerId: UUID? = null,
    var patientId: UUID? = null,

    //PatientInfo
    var presCode: String? = null,
    var pid: String? = null,
    var type: String? = null,
    var patientName: String? = null,
    var patientDob: LocalDate? = null,
    var approverId: UUID? = null,
    var approverName: String? = null,
    var genderId: UUID? = null,
    var genderName: String? = null,
    var patientPhoneNumber: String? = null,
    var patientAdmAddressId: UUID? = null,
    var patientAddress: String? = null,
    var patientFullAddress: String? = null,

    //Patients
    var stockDocumentPatients: List<StockDocumentPatientProjection> = emptyList(),
) {
}
