package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import vn.vietlife.core.constant.pharma.StorageExportStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface StockDocumentPresPendingProjection {
    fun getStockDocumentId(): UUID?
    fun getPresType(): String?
    fun getRegisterCode(): String?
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
}