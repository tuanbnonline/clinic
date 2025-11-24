package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.time.LocalDate
import java.util.*

interface UnregisteredConsumableRegisterServices {
    val registerServiceId: UUID?
    val registerServiceIdTime: String?
    val registerCode: String?
    val registerId: UUID?
    val registerOrderCode: String?
    val patientCode: String?
    val patientId: UUID?
    val patientName: String?
    val patientGender: String?
    val patientDob: LocalDate?
    val requestType: String?
    val userServiceName: String?
    val startTime: String?
    val serviceId: UUID?
    val serviceTypeCode: String?
    val examId: UUID?

}