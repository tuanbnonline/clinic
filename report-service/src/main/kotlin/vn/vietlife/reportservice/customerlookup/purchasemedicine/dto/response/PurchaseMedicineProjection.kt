package vn.vietlife.reportservice.customerlookup.purchasemedicine.dto.response

import java.math.BigDecimal

interface PurchaseMedicineProjection {
    fun getFeeNumber(): String?
    fun getPharmaName(): String?
    fun getUnitName(): String?
    fun getQuantity(): Double?
    fun getFeePriceBase(): BigDecimal?
    fun getFeeTotalRevenue(): BigDecimal?
    fun getFeeDiscount(): BigDecimal?
    fun getFeePaid(): BigDecimal?
}