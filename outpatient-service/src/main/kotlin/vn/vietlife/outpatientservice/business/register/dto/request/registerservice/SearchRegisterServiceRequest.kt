package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import java.time.LocalDate
import java.util.*

data class SearchRegisterServiceRequest(
    var specialtyId: UUID? = null,
    var registerCode: String? = null,
    var registerId: UUID? = null,
    var patientCode: String? = null,
    var patientName: String? = null,
    var dateOfBirth: LocalDate? = null,
    var dateOfBirthFrom: LocalDate? = null,
    var dateOfBirthTo: LocalDate? = null,
    var genderId: UUID? = null,
    var surgeryDate: LocalDate? = null,
    var createdAtFrom: LocalDate? = null,
    var createdAtTo: LocalDate? = null,
    var status: RegisterServiceStatus? = null,
    var procSurTypeId: UUID? = null,
    var departmentId: UUID? = null,
    var doctorExeName: String? = null,
    var serviceTypeId: UUID? = null,
    var serviceTypeCode: String? = null,
    var serviceId: UUID? = null,
    var serviceName: String? = null,
    var date: LocalDate? = null,

    var searchSource: SearchSource? = null,
) {
    enum class SearchSource {
        SURGERY_PROCEDURE
    }

}
