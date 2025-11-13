package vn.vietlife.reportservice.register.dto.projection

import java.math.BigDecimal
import java.time.LocalDate

interface RegisterProjection {
    val patientCode: String?
    val registerCode: String?
    val patientName: String?
    val patientGender: String?
    val patientAddress: String?
    val registerDate: LocalDate?
    val patientPhonenumber: String?
    val registerType: String?
    val registerSource: String?
    val registerReason: String?
    val registerEmpName: String?
    val registerNote: String?

}

interface RegisterServiceProjection {
    val serviceName: String?
    val payment: BigDecimal?
    val price: BigDecimal?
    val quantity: Double?
    val deptServiceName: String?
    val userServiceName: String?
}