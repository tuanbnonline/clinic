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
    fun saveTransactionLogSupplierByDetail(
        type: PharmaTransactionLogType,
        stockSupplier: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        if (detail.pharmaId == null || stockSupplier.storageInId == null || detail.batchNumber == null) {
            throw PharmaTransactionLogInvalidException(
                "notValid", "Cannot save transaction log"
            )
        }

        val quantityBefore =
            getQuantityBeforeByPharmaId(detail.pharmaId!!, stockSupplier.storageInId!!, detail.batchNumber!!)

        val pharmaTransactionLog = PharmaTransactionLog(
            pharmaId = detail.pharmaId,
            batchNumber = detail.batchNumber,
            expireDate = detail.expireDate,
            receiptId = stockSupplier.id,
            receiptCode = stockSupplier.code,
            receiptDate = stockSupplier.date,
            pricePurchase = detail.pricePurchase,
            priceCost = detail.priceCost,
            type = type,
            purposeId = stockSupplier.purposeId,
            stockDocumentId = stockSupplier.id,
            stockDocumentCode = stockSupplier.code,
            stockDocumentDate = stockSupplier.date,
            storageId = stockSupplier.storageInId,
            quantityBefore = quantityBefore,
            quantityTransaction = detail.quantity,
            quantityAfter = quantityBefore + (detail.quantity ?: 0.0),
            note = stockSupplier.textDescription,
        )
        return pharmaTransactionLogRepository.save(pharmaTransactionLog)
    }

    fun getQuantityBeforeByPharmaId(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
        docRef: UUID? = null,
    ): Double {
        return stockQuantityService.getTotalQuantityByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId,
            storageId,
            batchNumber,
            docRef
        )
    }

    fun saveTransactionLogWastageByDetail(
        type: PharmaTransactionLogType,
        stockWastage: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        return saveTransactionLogConsumptionByDetail(
            type = type,
            stockConsumption = stockWastage,
            detail = detail,
        )
    }

    fun saveTransactionLogConsumptionByDetail(
        type: PharmaTransactionLogType,
        stockConsumption: StockDocument,
        detail: StockDocumentDetail,
    ): PharmaTransactionLog {
        if (detail.pharmaId == null || stockConsumption.storageOutId == null || detail.batchNumber == null || detail.docReceiptId == null) {
            throw PharmaTransactionLogInvalidException(
                "notValid", "Cannot save transaction log"
            )
        }
        val stockSupplier = stockDocumentRepository.findById(detail.docReceiptId!!).orElseThrow {
            PharmaTransactionLogInvalidException("notValid", "Cannot found stock supplier")
        }
        //Tim theo
        val quantityBefore =
            getQuantityBeforeByPharmaId(
                detail.pharmaId!!,
                stockConsumption.storageOutId!!,
                detail.batchNumber!!,
                detail.docReceiptId!!
            )

        val pharmaTransactionLog = PharmaTransactionLog(
            pharmaId = detail.pharmaId,
            batchNumber = detail.batchNumber,
            expireDate = detail.expireDate,
            receiptId = stockSupplier.id,
            receiptCode = stockSupplier.code,
            receiptDate = stockSupplier.date,
            pricePurchase = detail.pricePurchase,
            priceCost = detail.priceCost,
            type = type,
            purposeId = stockConsumption.purposeId,
            stockDocumentId = stockConsumption.id,
            stockDocumentCode = stockConsumption.code,
            storageId = stockConsumption.storageOutId,
            quantityBefore = quantityBefore,
            quantityTransaction = if (detail.quantity != null) -detail.quantity!! else 0.0,
            quantityAfter = quantityBefore + (detail.quantity?.times(-1) ?: 0.0),
            note = stockConsumption.textDescription,
        )
        return pharmaTransactionLogRepository.save(pharmaTransactionLog)
    }


//    fun saveTransactionLogConsumptionByDetail(
//        type: PharmaTransactionLogType,
//        stockConsumption: StockDocument,
//        detail: StockDocumentDetail,
//    ): PharmaTransactionLog {
//        if (detail.pharmaId == null || stockConsumption.storageOutId == null || detail.batchNumber == null || detail.docReceiptId == null) {
//            throw PharmaTransactionLogInvalidException(
//                "notValid", "Cannot save transaction log"
//            )
//        }
//        val stockSupplier = stockDocumentRepository.findById(detail.docReceiptId!!).orElseThrow {
//            PharmaTransactionLogInvalidException("notValid", "Cannot found stock supplier")
//        }
//        //Tim theo
//        val quantityBefore =
//            getQuantityBeforeByPharmaId(
//                detail.pharmaId!!,
//                stockConsumption.storageOutId!!,
//                detail.batchNumber!!,
//                detail.docReceiptId!!
//            )
//
//        val pharmaTransactionLog = PharmaTransactionLog(
//            pharmaId = detail.pharmaId,
//            batchNumber = detail.batchNumber,
//            expireDate = detail.expireDate,
//            receiptId = stockSupplier.id,
//            receiptCode = stockSupplier.code,
//            receiptDate = stockSupplier.date,
//            pricePurchase = detail.pricePurchase,
//            priceCost = detail.priceCost,
//            type = type,
//            purposeId = stockConsumption.purposeId,
//            stockDocumentId = stockConsumption.id,
//            stockDocumentCode = stockConsumption.code,
//            storageId = stockConsumption.storageOutId,
//            quantityBefore = quantityBefore,
//            quantityTransaction = if (detail.quantity != null) -detail.quantity!! else 0.0,
//            quantityAfter = quantityBefore + (detail.quantity?.times(-1) ?: 0.0),
//            note = stockConsumption.textDescription,
//        )
//        return pharmaTransactionLogRepository.save(pharmaTransactionLog)
//    }


}