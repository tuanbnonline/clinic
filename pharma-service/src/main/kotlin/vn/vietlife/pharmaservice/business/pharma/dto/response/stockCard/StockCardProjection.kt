package vn.vietlife.pharmaservice.business.pharma.dto.response.stockCard

import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import java.time.LocalDate
import java.util.*

interface StockCardProjection {
    fun getReceiptId(): UUID?
    fun getReceiptCode(): String?
    fun getReceiptDate(): LocalDate?
    fun getBatchNumber(): String?
    fun getType(): PharmaTransactionLogType?
    fun getStockDocumentCode(): String?
    fun getStockDocumentDate(): LocalDate?
    fun getStorageIn(): String?
    fun getStorageOut(): String?
    fun getQuantityBefore(): Double?
    fun getQuantityTransaction(): Double?
    fun getQuantityAfter(): Double?
}