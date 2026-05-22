package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.stereotype.Service
import vn.vietlife.core.constant.pharma.PharmaTransactionLogType
import vn.vietlife.pharmaservice.business.pharma.entity.PharmaTransactionLog
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentDetail
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaTransactionLogRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.pharmaservice.business.stockForecasting.exception.PharmaTransactionLogInvalidException
import java.util.*
import kotlin.math.absoluteValue


@Service
class PharmaTransactionLogService(
    private val pharmaTransactionLogRepository: PharmaTransactionLogRepository,
    private val stockDocumentRepository: StockDocumentRepository,
    private val stockQuantityService: StorageStockQuantityService,
) {
    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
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
        requireNotNull(detail.pharmaId) { "PharmaId bắt buộc" }
        requireNotNull(storageId) { "StorageId bắt buộc" }
        requireNotNull(detail.batchNumber) { "BatchNumber bắt buộc" }

        val refDocument = stockRef ?: stockDocumentRepository.findById(
            detail.docReceiptId
                ?: throw PharmaTransactionLogInvalidException("notValid", "docReceiptId bắt buộc")
        )
            .orElseThrow { PharmaTransactionLogInvalidException("notValid", "Không tìm thấy nhà cung cấp") }
        //Day la ban ghi sau khi da bi +/- ben nghiep vu chinh, nghia la day la quantityAfter
        val storageStockQuantity =
            getStorageStockQuantity(detail.pharmaId!!, storageId, detail.batchNumber!!, refDocument.id!!)

        val quantityAfter = storageStockQuantity?.quantity ?: 0.0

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
            quantityBefore = quantityAfter - quantity,
            quantityTransaction = quantity.absoluteValue,
            quantityAfter = quantityAfter,
            note = stockDocument.textDescription,
        )
        return pharmaTransactionLogRepository.save(pharmaTransactionLog)
    }

    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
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

    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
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

    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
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

    fun getStorageStockQuantity(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
        docRef: UUID,
    ): StorageStockQuantity? {
        return stockQuantityService.findByStorageIdAndPharmaIdAndBatchNumberAndDocRef(
            pharmaId = pharmaId,
            storageId = storageId,
            batchNumber = batchNumber,
            docRef = docRef
        )
    }

    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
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

    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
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

    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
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

    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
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

    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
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

    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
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

    /**
     *  Luôn lưu log sau khi đã cộng trừ vào kho, nghĩa đã để hàm lưu log dưới hàm cộng trừ vào kho
     *
     * */
    fun saveTransactionLogStorageBeginningByDetail(
        stockDocument: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogCommon(
            type = PharmaTransactionLogType.RECEIPT,
            stockDocument = stockDocument,
            detail = detail,
            stockRef = stockDocument
        )
    }


}