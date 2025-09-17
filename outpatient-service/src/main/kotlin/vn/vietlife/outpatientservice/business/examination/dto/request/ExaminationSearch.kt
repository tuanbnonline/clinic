package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class ExaminationSearch(
    var pid: String?,
    var fullName: String?,
    var registerCode: String?,
    val examStatus: ExaminationStatus?,
    var registerDateFrom: LocalDate?,
    var registerDateTo: LocalDate?,
    var registerDateTimeFrom: LocalDateTime?,
    var registerDateTimeTo: LocalDateTime?,
    val departmentId: UUID?,
    val registerType: UUID?
) {

}