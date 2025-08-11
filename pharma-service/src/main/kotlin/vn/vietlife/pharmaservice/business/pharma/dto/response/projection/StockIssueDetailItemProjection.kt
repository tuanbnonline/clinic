package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.util.*

interface StockIssueDetailItemProjection : StockDocDetailItemProjection {
    override fun getId(): UUID?

    override fun getPharmaId(): UUID?

    override fun getPharmaName(): String?

    override fun getUnitId(): UUID?

    override fun getUnitName(): String?

    fun getStockAmount(): Double?

    fun getRequestQuantity(): Double?
}