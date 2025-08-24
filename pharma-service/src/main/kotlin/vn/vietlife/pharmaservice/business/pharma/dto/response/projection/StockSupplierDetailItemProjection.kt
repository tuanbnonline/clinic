package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface StockSupplierDetailItemProjection : StockDocDetailItemProjection {
    override fun getId(): UUID?
    override fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    override fun getPharmaName(): String?
    fun getBatchNumber(): String?
    fun getRegisterNumber(): String?
    fun getImportNumber(): String?
    override fun getUnitId(): UUID?
    override fun getUnitName(): String?
    fun getQuantity(): Long?
    fun getExpireDate(): LocalDate?
    fun getPriceSell(): BigDecimal?
    fun getVatRate(): Double?
    fun getVatValue(): BigDecimal?
    fun getOtherTaxRate(): Double?
    fun getOtherTaxValue(): BigDecimal?
    fun getTotalPayment(): BigDecimal?
    fun getPriceTypeName(): String?
    fun getPriceTypeId(): UUID?


    fun getPriceCost(): BigDecimal?
    fun getPricePurchase(): BigDecimal?
    fun getRequestQuantity(): Long?
    fun getTotalCostValue(): BigDecimal?
    fun getTotalPurchaseValue(): BigDecimal?
}