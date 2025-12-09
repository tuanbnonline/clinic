package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.time.LocalDateTime
import java.util.*

interface PrescriptionHistoryProjection {
    fun getSiteId(): UUID?
    fun getSiteName(): String?
    fun getRegisterId(): UUID?
    fun getRegisterCode(): String?
    fun getExamId(): UUID?
    fun getExamCode(): String?
    fun getType(): String?
    fun getTypeName(): String?
    fun getPrescriptionId(): UUID?
    fun getPrescriptionCode(): String?
    fun getPrescriptionDate(): LocalDateTime?
    fun getPrescriptionStatus(): String?
    fun getExamStatus(): String?
    fun getDoctorId(): UUID?
    fun getDoctorName(): String?
    fun getDispensingDate(): LocalDateTime?
    fun getDispenserId(): UUID?
    fun getDispenserName(): String?
}