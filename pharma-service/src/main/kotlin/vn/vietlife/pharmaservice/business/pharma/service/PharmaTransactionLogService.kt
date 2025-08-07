package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.stereotype.Service
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTransactionLog
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTransactionLogRepository


@Service
class PharmaTransactionLogService(
    private val pharmaTransactionLogRepository: PharmaTransactionLogRepository,
    private val stockQuantityService: StorageStockQuantityService,
) {
    fun saveTransactionLogByDetail(
        type: PharmaTransactionLogType,
        stockDocument: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {

        val pharmaTransactionLog = PharmaTransactionLog(
            pharmaId = detail.pharmaId,
            batchNumber = detail.batchNumber,
            expireDate = detail.expireDate,
//                receiptId=stockDocument.id,
//                receiptCode=stockDocument.code,
//                receiptDate=detail.receiptDate,
            pricePurchase = detail.pricePurchase,
            priceCost = detail.priceCost,
            type = type,
            purposeId = stockDocument.purposeId,
            stockDocumentId = stockDocument.id,
            stockDocumentCode = stockDocument.code,
            storageId = stockDocument.storageInId,
//                quantityBefore=detail.quantityBefore,
//                quantityTransaction=detail.quantityTransaction,
//                quantityAfter=detail.quantityAfter,
            note = stockDocument.textDescription,
        )
        return pharmaTransactionLog
    }


}