package vn.vietlife.outpatientservice.business.examination.dto.response.projecttion

import java.time.LocalDateTime

interface ExamHistoryProjection {
    fun getMedicalTreatmentType(): Long?
    fun getMedicalTreatmentName(): String?
    fun getSiteId(): Long?
    fun getSiteName(): String?
    fun getReceptionTime(): LocalDateTime?
    fun getRegisterId(): Long?
    fun getRegisterCode(): String?
    fun getExamId(): Long?
    fun getExamNumber(): String?
    fun getPrescriptionId(): Long?
    fun getPrescriptionCode(): String?
    fun getIcdCodes(): String?
    fun getExamStatus(): Int?
    fun getFinishedAt(): LocalDateTime?
}