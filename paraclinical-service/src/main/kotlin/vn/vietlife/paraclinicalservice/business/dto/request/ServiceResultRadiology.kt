package vn.vietlife.paraclinicalservice.business.dto.request

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class ServiceResultRadiologyRequest(
    var registerCode: String?,
    var registerOrderNumber: String?,
    var patientName: String?,
    var fromDateOfBirth: LocalDateTime?,
    var toDateOfBirth: LocalDateTime?,
    var deptOrder: UUID?,
    var fromDateOrder: LocalDateTime?,
    var toDateOrder: LocalDateTime?,
    var requestType: UUID?,
    var deptService: UUID?,
    var serviceGroupId: UUID?,
    var serviceTypeCode: String?,
    var registerServiceStatus: RegisterServiceStatus?,
)

