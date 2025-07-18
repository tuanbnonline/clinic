package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.time.LocalDate

interface StockTransferDetailItemProjection : StockDocDetailItemProjection {
    override fun getId(): Long?

    override fun getPharmaId(): Long?

    override fun getPharmaName(): String?

    override fun getUnitId(): Long?

    override fun getUnitName(): String?

    fun getBatchNumber(): String?

    fun getExpireDate(): LocalDate?

    fun getStockAmount(): Double?

    fun getPlanning(): Double?

    fun getQuantity(): Double?
}