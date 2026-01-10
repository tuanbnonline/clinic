package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.stereotype.Service
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTransactionLog
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTransactionLogRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.pharmaservice.business.stockForecasting.exception.PharmaTransactionLogInvalidException
import java.util.*


@Service
class PharmaTransactionLogService(
    private val pharmaTransactionLogRepository: PharmaTransactionLogRepository,
    private val stockDocumentRepository: StockDocumentRepository,
    private val stockQuantityService: StorageStockQuantityService,
) {
    private fun saveTransactionLogCommon(
        type: PharmaTransactionLogType,
        stockDocument: StockDocument,
        detail: StockDocumentDetail,
        stockRef: StockDocument? = null,
    ): PharmaTransactionLog {
        val storageId = when (type) {
            PharmaTransactionLogType.RECEIPT -> stockDocument.storageInId
            PharmaTransactionLogType.ISSUE -> stockDocument.storageOutId
        }
        requireNotNull(detail.pharmaId) { "PharmaId is required" }
        requireNotNull(storageId) { "StorageId is required" }
        requireNotNull(detail.batchNumber) { "BatchNumber is required" }

        val refDocument = stockRef ?: stockDocumentRepository.findById(
            detail.docReceiptId
                ?: throw PharmaTransactionLogInvalidException("notValid", "docReceiptId is required")
        )
            .orElseThrow { PharmaTransactionLogInvalidException("notValid", "Cannot found stock supplier") }
        val quantityBefore =
            getQuantityBeforeByPharmaId(detail.pharmaId!!, storageId, detail.batchNumber!!)

        val quantity = when (type) {
            PharmaTransactionLogType.RECEIPT -> detail.quantity ?: 0.0
            PharmaTransactionLogType.ISSUE -> -(detail.quantity ?: 0.0)
        }


        val pharmaTransactionLog = PharmaTransactionLog(
            pharmaId = detail.pharmaId,
            batchNumber = detail.batchNumber,
            expireDate = detail.expireDate,
            receiptId = refDocument.id,
            receiptCode = refDocument.code,
            receiptDate = refDocument.date,
            pricePurchase = detail.pricePurchase,
            priceCost = detail.priceCost,
            priceSell = detail.priceSell,
            type = type,
            purposeId = stockDocument.purposeId,
            stockDocumentId = stockDocument.id,
            stockDocumentCode = stockDocument.code,
            stockDocumentDate = stockDocument.date,
            storageId = storageId,
            quantityBefore = quantityBefore,
            quantityTransaction = quantity,
            quantityAfter = quantityBefore + quantity,
            note = stockDocument.textDescription,
        )
        return pharmaTransactionLogRepository.save(pharmaTransactionLog)
    }

    fun saveTransactionLogSupplierByDetail(
        stockSupplier: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogCommon(
            type = PharmaTransactionLogType.RECEIPT,
            stockDocument = stockSupplier,
            detail = detail,
            stockRef = stockSupplier
        )
    }

    fun saveTransactionLogInventoryCheckIncreaseByDetail(
        stock: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogCommon(
            type = PharmaTransactionLogType.RECEIPT,
            stockDocument = stock,
            detail = detail,
        )
    }

    fun saveTransactionLogInventoryCheckDecreaseByDetail(
        stock: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogCommon(
            type = PharmaTransactionLogType.ISSUE,
            stockDocument = stock,
            detail = detail,
        )
    }

    fun getQuantityBeforeByPharmaId(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
        docRef: UUID? = null,
    ): Double {
        return stockQuantityService.getTotalQuantityByPharmaIdAndStorageIdAndBatchNumberAndDocRef(
            pharmaId,
            storageId,
            batchNumber,
            docRef
        )
    }

    fun saveTransactionLogWastageByDetail(
        stockWastage: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogCommon(
            type = PharmaTransactionLogType.ISSUE,
            stockDocument = stockWastage,
            detail = detail,
        )
    }

    fun saveTransactionLogConsumptionByDetail(
        stockConsumption: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogCommon(
            type = PharmaTransactionLogType.ISSUE,
            stockDocument = stockConsumption,
            detail = detail,
        )
    }


    fun saveTransactionLogDrugDisposalByDetail(
        stockDocument: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogCommon(
            type = PharmaTransactionLogType.ISSUE,
            stockDocument = stockDocument,
            detail = detail,
        )
    }

    fun saveTransactionLogPresByDetail(
        stockDocument: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogCommon(
            type = PharmaTransactionLogType.ISSUE,
            stockDocument = stockDocument,
            detail = detail,
        )
    }

    fun saveTransactionLogTransferIssueByDetail(
        stockDocument: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogCommon(
            type = PharmaTransactionLogType.ISSUE,
            stockDocument = stockDocument,
            detail = detail,
        )
    }


    fun saveTransactionLogTransferReceiptByDetail(
        stockDocument: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogCommon(
            type = PharmaTransactionLogType.RECEIPT,
            stockDocument = stockDocument,
            detail = detail,
        )
    }


}