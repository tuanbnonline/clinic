package vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres

import com.fasterxml.jackson.annotation.JsonInclude
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockPresDetailResponse(


    var id: UUID? = null,
    var code: String? = null,
    var presCode: String? = null,
    var registerId: UUID? = null,
    var patientId: UUID? = null,
    var patientCode: String? = null,

    var customerName: String? = null,
    var customerPhone: String? = null,
    var customerGender: UUID? = null,
    var customerDob: LocalDate? = null,
    var customerAddId: UUID? = null,
    var customerAddText: String? = null,
    var customerFulladd: String? = null,
    var alreadyPaid: Boolean? = null,

    var items: List<StockPresDetailItemProjection>? = mutableListOf(),
)

@JsonInclude(JsonInclude.Include.NON_NULL)
interface StockPresDetailItemProjection {
    fun getId(): UUID?
    fun getPsdDetailId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaName(): String?
    fun getStorageOutId(): UUID?
    fun getUnitId(): UUID?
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
    fun getTotalPurchaseValue(): BigDecimal?
    fun getGuideUserText(): String?

    fun getMorningDosageFrequencyId(): UUID?
    fun getMorningQtyPerDosage(): String?
    fun getNoonDosageFrequencyId(): UUID?
    fun getNoonQtyPerDosage(): String?
    fun getEveningDosageFrequencyId(): UUID?
    fun getEveningQtyPerDosage(): String?
    fun getDuringDay(): Long?
    fun getRouteId(): UUID?
    fun getNote(): String?
    fun getPreQuantity(): Double?
}
