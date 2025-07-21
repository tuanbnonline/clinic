package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.time.LocalDateTime

interface WaitingTestSearchProjection {
    fun sid(): String?
    fun registerCode(): String?
    fun patientName(): String?
    fun orderAt(): LocalDateTime?
    fun deptName(): String?
    fun orderName(): String?
    fun serviceGroupName(): String?
    fun collectedAt(): LocalDateTime?
}