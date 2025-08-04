package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

interface StockIssueDetailItemProjection : StockDocDetailItemProjection {
    override fun getId(): Long?

    override fun getPharmaId(): Long?

    override fun getPharmaName(): String?

    override fun getUnitId(): Long?

    override fun getUnitName(): String?

    fun getStockAmount(): Double?

    fun getRequestQuantity(): Double?
}