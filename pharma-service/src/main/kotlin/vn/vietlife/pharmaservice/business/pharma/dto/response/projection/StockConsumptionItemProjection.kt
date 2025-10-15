package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface StockConsumptionItemProjection {
    fun getId(): UUID?
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getQuantity(): Double?
    fun getBatchNumber(): String?

    fun getExpireDate(): LocalDate?

    fun getPriceCost(): Double?
    fun getTotalCostValue(): BigDecimal?

    fun getDocReceiptId(): UUID?
    fun getDocRefId(): UUID?

}