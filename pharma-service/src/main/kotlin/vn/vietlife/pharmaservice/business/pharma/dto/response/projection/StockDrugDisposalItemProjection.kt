package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface StockDrugDisposalItemProjection : StockDocDetailItemProjection {
    override fun getId(): UUID?

    override fun getPharmaId(): UUID?

    override fun getPharmaName(): String?

    override fun getUnitId(): UUID?

    override fun getUnitName(): String?

    fun getBatchNumber(): String?

    fun getQuantity(): String?

    fun getExpireDate(): LocalDate?

    fun getCostPrice(): Double?

    fun getTotalCostPrice(): BigDecimal?

    fun getReason(): Long?

    fun getReasonName(): String?
}