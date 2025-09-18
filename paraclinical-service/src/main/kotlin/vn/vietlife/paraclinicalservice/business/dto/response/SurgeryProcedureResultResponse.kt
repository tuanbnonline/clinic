package vn.vietlife.paraclinicalservice.business.dto.response

import org.springframework.web.multipart.MultipartFile
import java.time.LocalDateTime
import java.util.*

data class SurgeryProcedureResultResponse(
    val general: SurgeryProcedureResultGeneral? = null,
    val users: MutableList<SurgeryProcedureResultUser>? = mutableListOf(),
)

data class SurgeryProcedureResultGeneral(
    var practiceMethodId: UUID?,
    var anesthesiaTypeId: UUID?,
    var startTime: LocalDateTime?,
    var endTime: LocalDateTime?,
    var deptOrderId: UUID?,
    var reportedTime: LocalDateTime?,
    //Id nhan vien
    var reportedById: UUID?,
    var summary: String?,
    var conclusion: String?,
    var reportFile: MultipartFile?,
    var signedTime: LocalDateTime?,
    //Id nhan vien
    var signedById: UUID?,
)

data class SurgeryProcedureResultUser(
    var roleId: UUID? = null,
    var employeeId: UUID? = null,
    var roleName: String? = null,
    var employeeName: String? = null,
    var proTitleId: UUID? = null,
    var proTitleName: String? = null,
)
