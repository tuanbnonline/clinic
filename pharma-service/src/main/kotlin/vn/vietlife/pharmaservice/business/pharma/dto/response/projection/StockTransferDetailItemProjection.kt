package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import java.time.LocalDate
import java.util.*

interface StockTransferDetailItemProjection : StockDocDetailItemProjection {
    override fun getId(): UUID?

    override fun getPharmaId(): UUID?

    override fun getPharmaName(): String?

    override fun getUnitId(): UUID?

    override fun getUnitName(): String?

    fun getBatchNumber(): String?

    fun getExpireDate(): LocalDate?

    fun getStockAmount(): Double?

    fun getPlanning(): Double?

    fun getQuantity(): Double?

    fun getDocReceiptId(): UUID?
}