package vn.vietlife.outpatientservice.business.examination.dto.request

import vn.vietlife.core.constant.outpatient.ExaminationStatus
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class ExaminationSearch(
    var pid: String?,
    var fullName: String?,
    var registerCode: String?,
    val examStatus: ExaminationStatus?,
    val registerServiceStatus: RegisterServiceStatus?,
    var registerDateFrom: LocalDate?,
    var registerDateTo: LocalDate?,
    var registerDateTimeFrom: LocalDateTime?,
    var registerDateTimeTo: LocalDateTime?,
    val departmentId: UUID?,
    val registerType: UUID?,
)