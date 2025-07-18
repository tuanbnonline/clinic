package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDate

interface StockDrugDisposalItemProjection : StockDocDetailItemProjection {
    override fun getId(): Long?

    override fun getPharmaId(): Long?

    override fun getPharmaName(): String?

    override fun getUnitId(): Long?

    override fun getUnitName(): String?

    fun getBatchNumber(): String?

    fun getQuantity(): String?

    fun getExpireDate(): LocalDate?

    fun getCostPrice(): Double?

    fun getTotalCostPrice(): BigDecimal?

    fun getReason(): Long?

    fun getReasonName(): String?
}