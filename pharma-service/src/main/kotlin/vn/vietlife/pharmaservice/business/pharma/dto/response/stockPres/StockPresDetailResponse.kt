package vn.vietlife.pharmaservice.business.pharma.dto.response.stockPres

import java.math.BigDecimal
import java.time.LocalDate

data class StockPresDetailResponse(


    var id: Long? = null,
    var code: String? = null,
    var registerId: Long? = null,
    var patientId: Long? = null,

    var customerName: String? = null,
    var customerPhone: String? = null,
    var customerGender: Long? = null,
    var customerDob: LocalDate? = null,
    var customerAddId: Long? = null,
    var customerAddText: String? = null,
    var customerFulladd: String? = null,

    var items: List<StockPresDetailItemProjection>? = mutableListOf(),
)

interface StockPresDetailItemProjection {
    fun getPharmaId(): Long?
    fun getPharmaName(): String?
    fun getStorageOutId(): Long?
    fun getUnitId(): Long?
    fun getUnitName(): String?
    fun getRequestQuantity(): Double?
    fun getQuantity(): Double?
    fun getBatchNumber(): String?
    fun getPriceSell(): BigDecimal?
    fun getPrice(): BigDecimal?
    fun getVatRate(): Double?
    fun getVatValue(): BigDecimal?
    fun getDiscountRate(): Double?
    fun getDiscountValue(): BigDecimal?
    fun getTotalPayment(): BigDecimal?
    fun getGuideUserText(): String?
}
