package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDate

interface StockConsumptionItemProjection {
    fun getId(): Long?
    fun getPharmaId(): Long?
    fun getPharmaCode(): String?
    fun getUnitId(): Long?
    fun getUnitName(): String?
    fun getQuantity(): Double?
    fun getBatchNumber(): String?

    fun getExpireDate(): LocalDate?

    fun getPriceCost(): Double?
    fun getTotalCostValue(): BigDecimal?

    fun getDocReceiptId(): Long?

}