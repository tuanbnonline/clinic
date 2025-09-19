package vn.vietlife.paraclinicalservice.business.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class SurgeryProcedureResultResponse(
    val general: SurgeryProcedureResultGeneral? = null,
    val users: MutableList<SurgeryProcedureResultUser>? = mutableListOf(),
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
    fun getAnesthesiaTypeId(): UUID?
    fun getDeptOrderId(): UUID?
    fun getReportedTime(): LocalDateTime?

    //Id nhan vien
    fun getReportedById(): UUID?
    fun getConclusion(): String?
    fun getSignedTime(): LocalDateTime?

    //Id nhan vien
    fun getSignedById(): UUID?
}

interface SurgeryProcedureResultUser {
    fun getRoleId(): UUID?
    fun getEmployeeId(): UUID?
    fun getRoleName(): String?
    fun getEmployeeName(): String?
    fun getProTitleId(): UUID?
    fun getProTitleName(): String?
}
