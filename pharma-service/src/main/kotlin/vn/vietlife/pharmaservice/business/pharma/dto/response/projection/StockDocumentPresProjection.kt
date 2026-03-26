package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import vn.vietlife.core.constant.pharma.StorageExportStatus
import vn.vietlife.pharmaservice.business.constant.PresType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

interface StockDocumentPresProjection {
    fun getStockDocumentId(): UUID?
    fun getPresType(): PresType?
    fun getRegisterCode(): String?
    fun getStockCode(): String?
    fun getPresCode(): String?
    fun getPatientCode(): String?
    fun getPatientName(): String?
    fun getGender(): String?
    fun getPatientDob(): LocalDate?
    fun getPatientAdd(): String?
    fun getCreatedAt(): LocalDateTime?
    fun getApproverName(): String?
    fun getPaymentStatus(): String?
    fun getStorageExportStatus(): StorageExportStatus?
    fun getIsReceived(): Boolean?
    fun getDoctorName(): String?
    fun getFeeDate(): LocalDate?
    fun getFeeTime(): LocalTime?
}