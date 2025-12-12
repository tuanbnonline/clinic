package vn.vietlife.paraclinicalservice.business.dto.response

import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class SurgeryProcedureResultResponse(
    val general: SurgeryProcedureResultGeneral? = null,
    val users: MutableList<SurgeryProcedureResultUser>? = mutableListOf(),
    val attachment: AttachmentFeignResponse? = null,
)

interface SurgeryProcedureResultGeneral {
    fun getId(): UUID
    fun getResultHeaderId(): UUID?
    fun getServiceDetailId(): UUID?
    fun getPatientId(): UUID?
    fun getProcedureDatetime(): LocalDate?
    fun getStartTime(): LocalDateTime?
    fun getEndTime(): LocalDateTime?
    fun getSummary(): String?

    fun getPracticeMethodId(): UUID?
    fun getPracticeMethodName(): String?
    fun getAnesthesiaTypeId(): UUID?
    fun getAnesthesiaTypeName(): String?
    fun getDeptServiceId(): UUID?
    fun getReportedTime(): LocalDateTime?

    //Id nhan vien
    fun getReportedById(): UUID?
    fun getReportedByName(): String?
    fun getConclusion(): String?
    fun getSignedTime(): LocalDateTime?

    //Id nhan vien
    fun getSignedById(): UUID?
    fun getSignedByName(): String?
}

interface SurgeryProcedureResultUser {
    fun getRoleId(): UUID?
    fun getEmployeeId(): UUID?
    fun getRoleName(): String?
    fun getEmployeeName(): String?
    fun getProTitleId(): UUID?
    fun getProTitleName(): String?
}
