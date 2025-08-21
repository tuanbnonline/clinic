package vn.vietlife.utils.feign.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class ExamResponse(
    var id: UUID? = null,
    var siteId: UUID? = null,
    var registerId: UUID? = null,
    var patientId: UUID? = null,
    var serviceId: UUID? = null,
    var deptId: UUID? = null,
    var doctorId: UUID? = null,
    var protocolId: UUID? = null,
    var examNumber: String? = null,
//    var examDocType: ExaminationDocType? = null,
    var examDate: LocalDate? = null,
    var examTime: LocalDateTime? = null,
//    var examStatus: ExaminationStatus? = null,
    var finishedAt: LocalDateTime? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
)
