package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.time.LocalDate
import java.time.LocalDateTime

interface StockDocumentPresPendingProjection {
    fun getStockDocumentId(): Long?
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
}