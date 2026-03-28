package vn.vietlife.pharmaservice.business.pharma.dto.response.stockiosummary

import java.util.*

interface StockIOSummaryProjection {
    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?
    fun getStartQuantity(): Double?
    fun getTotalIn(): Double?
    fun getTotalOut(): Double?
    fun getEndQuantity(): Double?

    fun getTotalAmountBefore(): Double?
    fun getTotalAmountIn(): Double?
    fun getTotalAmountOut(): Double?
    fun getTotalAmountAfter(): Double?
}