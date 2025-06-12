package vn.vietlife.outpatientservice.business.examination.dto.response.projecttion

import java.time.LocalDateTime

interface PrescriptionHistoryProjection {
    fun getSiteId(): Long?
    fun getSiteName(): String?
    fun getRegisterId(): Long?
    fun getRegisterCode(): String?
    fun getExamId(): Long?
    fun getExamCode(): String?
    fun getPharmaType(): Long?
    fun getPharmaTypeName(): String?
    fun getPrescriptionId(): Long?
    fun getPrescriptionCode(): String?
    fun getPrescriptionDate(): LocalDateTime?
    fun getPrescriptionStatus(): Int?
    fun getExamStatus(): Int?
    fun getDoctorId(): Long?
    fun getDoctorName(): String?
    fun getDispensingDate(): LocalDateTime?
    fun getDispenserId(): Long?
    fun getDispenserName(): String?
}