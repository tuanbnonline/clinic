package vn.vietlife.paraclinicalservice.business.dto.request

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultProcUser
import java.time.LocalDateTime
import java.util.*

data class SurgeryProcedureResultRequest(
    @field:Valid
    @field:NotNull
    var general: SurgeryProcedureResultGeneral? = null,
    var users: MutableList<SurgeryProcedureResultUser> = mutableListOf(),
) {
    fun toServiceResultHeader(): ServiceResultHeader {
        return ServiceResultHeader(
            id = this.general?.serviceResultHeaderId,
            registerServiceId = this.general?.registerServiceId,
            deptService = this.general?.deptServiceId,
            reportedBy = this.general?.reportedById,
            reportedAt = this.general?.reportedTime,
            signedBy = this.general?.signedById,
            signedAt = this.general?.signedTime,
            practiceMethod = this.general?.practiceMethodId

        )
    }
}

data class SurgeryProcedureResultGeneral(
    var serviceResultHeaderId: UUID? = null,

    @field:NotNull
    var registerServiceId: UUID,
    var registerOrderId: UUID? = null,

    var practiceMethodId: UUID? = null,
    var anesthesiaTypeId: UUID? = null,
    var startTime: LocalDateTime? = null,
    var endTime: LocalDateTime? = null,
    var deptServiceId: UUID? = null,
    var reportedTime: LocalDateTime? = null,
    //Id nhan vien
    var reportedById: UUID? = null,
    var summary: String? = null,
    var resultConclusion: String? = null,
    var reportFile: MultipartFile? = null,
    var deleteFile: Boolean = false,
    var signedTime: LocalDateTime? = null,
    //Id nhan vien
    var signedById: UUID? = null,
)

data class SurgeryProcedureResultUser(
    var id: UUID? = null,
    var roleId: UUID? = null,
    var employeeId: UUID? = null,
) {
    fun toServiceProcUser(
        serviceResultProcId: UUID,
        serviceOrderId: UUID? = null,
        serviceDetailId: UUID? = null,
    ): ServiceResultProcUser {
        return ServiceResultProcUser(
            serviceOrderId = serviceOrderId,
            serviceDetailId = serviceDetailId,
            serviceResultProcId = serviceResultProcId,
            id = this.id,
            roleId = this.roleId,
            employeeId = this.employeeId
        )
    }
}
