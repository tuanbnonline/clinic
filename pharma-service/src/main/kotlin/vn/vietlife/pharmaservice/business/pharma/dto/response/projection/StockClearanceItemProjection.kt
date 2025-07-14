package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDate

interface StockClearanceItemProjection : StockDocDetailItemProjection {
    override fun getId(): Long?

    override fun getPharmaId(): Long?

    override fun getPharmaName(): String?

    override fun getUnitId(): Long?

    override fun getUnitName(): String?

    fun getBatchNumber(): String?

    fun getQuantity(): String?

    fun getExpireDate(): LocalDate?

    fun getPriceCost(): Double?

    fun getTotalCostValue(): BigDecimal?

    fun getPriceSell(): Double?

    fun getTotalPayment(): BigDecimal?

    fun getReason(): Long?

    fun getReasonName(): String?
}