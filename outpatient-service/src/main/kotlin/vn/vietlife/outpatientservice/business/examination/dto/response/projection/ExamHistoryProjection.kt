package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.time.LocalDateTime
import java.util.*

interface ExamHistoryProjection {
    fun getMedicalTreatmentType(): UUID?
    fun getMedicalTreatmentName(): String?
    fun getSiteId(): UUID?
    fun getSiteName(): String?
    fun getReceptionTime(): LocalDateTime?
    fun getRegisterId(): UUID?
    fun getRegisterCode(): String?
    fun getExamId(): UUID?
    fun getExamNumber(): String?
    fun getPrescriptionId(): UUID?
    fun getPrescriptionCode(): String?
    fun getIcdCodes(): String?
    fun getExamStatus(): String?
    fun getFinishedAt(): LocalDateTime?
}