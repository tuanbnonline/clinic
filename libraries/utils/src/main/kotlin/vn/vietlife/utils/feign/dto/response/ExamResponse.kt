package vn.vietlife.utils.feign.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class ExamResponse(
    var id: Long? = null,
    var siteId: Long? = null,
    var registerId: Long? = null,
    var patientId: Long? = null,
    var serviceId: Long? = null,
    var deptId: Long? = null,
    var doctorId: Long? = null,
    var protocolId: Long? = null,
    var examNumber: String? = null,
//    var examDocType: ExaminationDocType? = null,
    var examDate: LocalDate? = null,
    var examTime: LocalDateTime? = null,
//    var examStatus: ExaminationStatus? = null,
    var finishedAt: LocalDateTime? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
)
