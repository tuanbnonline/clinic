package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchOrdered
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchesWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchPharmaWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity.GetAllByStorageAndPharmaIdsRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity.SearchStorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.dto.response.StorageStockQuantityDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaTypeStorageProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StorageStockQuantityProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StorageStockQuantitySummary
import vn.vietlife.pharmaservice.business.pharma.entity.StorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockQuantityException
import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockQuantityNotEnoughException
import vn.vietlife.pharmaservice.business.pharma.exception.StorageStockQuantityNotFoundException
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentDetailRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StockDocumentRepository
import vn.vietlife.pharmaservice.business.pharma.repository.StorageStockQuantityRepository
import vn.vietlife.utils.feign.dto.request.StorageBatchUsed
import vn.vietlife.utils.feign.dto.request.pharma.StorageStockQuantityFeignRequest
import vn.vietlife.utils.string.StringFormat
import java.util.*

@Service
@Transactional
class StorageStockQuantityService(
    private val storageStockQuantityRepository: StorageStockQuantityRepository,
    private val stockDocumentRepository: StockDocumentRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository
) {
    fun getStorageQuantityByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): Double {
        return storageStockQuantityRepository.getStockRemainByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId,
            storageId,
            batchNumber,
        )
    }

    fun getStorageQuantityMinusBookingByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): Double {
        return storageStockQuantityRepository.getStockRemainByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId,
            storageId,
            batchNumber,
        ).also {
            if (it < 0.0) {
                throw StorageStockQuantityException(
                    "stockBookingMoreThanStockStorage",
                    "Số lượng chiếm tồn nhiều hơn số lương thực tế"
                )
            }
        }
    }


    fun getStockByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): StorageStockQuantity {
        return storageStockQuantityRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            pharmaId, storageId, batchNumber
        ) ?: throw StorageStockQuantityNotFoundException("notFound", "Not found storage stock quantity")
    }


    fun getTotalQuantityByPharmaIdAndStorageId(
        pharmaId: UUID,
        storageId: UUID,
    ): Double {
        return storageStockQuantityRepository.getTotalQuantityByPharmaIdAndStorageId(
            pharmaId,
            storageId
        )
    }

    fun searchPharmaWithRemain(
        search: SearchPharmaWithRemainDTO,
        pageable: Pageable,
    ): Page<StorageStockQuantityProjection> {
        return storageStockQuantityRepository.searchPharmaWithRemain(search, pageable)
    }

    fun searchBatchesWithRemain(
        search: SearchBatchesWithRemainDTO,
        pageable: Pageable,
    ): Page<StorageStockQuantityDTO> {
        return storageStockQuantityRepository.searchBatchesWithRemain(search, pageable)
    }

    fun save(entity: StorageStockQuantity): StorageStockQuantity {
        return storageStockQuantityRepository.save(entity)
    }

    fun getById(id: UUID): StorageStockQuantity {
        return storageStockQuantityRepository.findById(id)
            .orElseThrow { StorageStockQuantityNotFoundException("notFound", "Not found") }
    }

    fun delete(id: UUID) {
        return getById(id).run {
            storageStockQuantityRepository.delete(this)
        }
    }

    fun checkPharmaWithRemain(pharmaIds: List<UUID>, storageId: UUID) =
        storageStockQuantityRepository.checkPharmaRemain(pharmaIds.toTypedArray(), storageId)


    fun plusQuantityByStorageStock(
        quantity: Double,
        storageStockQuantity: StorageStockQuantity,
    ) {
        val current = storageStockQuantityRepository.findFirstByPharmaIdAndStorageIdAndBatchNumber(
            storageStockQuantity.pharmaId!!, storageStockQuantity.storageId!!, storageStockQuantity.batchNumber!!
        )
        if (current == null) {
            storageStockQuantityRepository.save(storageStockQuantity)
        } else {
            current.quantity = current.quantity?.plus(quantity)
            storageStockQuantityRepository.save(current)
        }
    }

    fun getByPharmaTypeStorage(keyword: String?, pharmaType: UUID, storageId: UUID): List<PharmaTypeStorageProjection> {
        val keywordQuery = StringFormat.addWildcards(keyword)
        return storageStockQuantityRepository.findByPharmaTypeStorage(keywordQuery, pharmaType, storageId)
    }

    fun getPharmaBatchStorage(pharmaId: UUID, storageId: UUID) =
        storageStockQuantityRepository.findBatchStorage(pharmaId, storageId)

    fun removeBatchEmpty(usedBatches: List<StorageBatchUsed>) {
        usedBatches.forEach {
            val storageStockQuantity = storageStockQuantityRepository.findById(it.storageStockQuantityId).orElse(null)
                ?: return@forEach

            val stockQuantity = storageStockQuantity.quantity ?: return@forEach
            val usedQuantity = it.quantity

            when {
                stockQuantity == usedQuantity -> {
                    storageStockQuantityRepository.delete(storageStockQuantity)
                }

                stockQuantity > usedQuantity -> {
                    storageStockQuantity.quantity = stockQuantity - usedQuantity
                    storageStockQuantityRepository.save(storageStockQuantity)
                }

                stockQuantity < usedQuantity -> {
                    throw StorageStockQuantityNotEnoughException("notEnough", "Not enough quantity pharma")
                }
            }
        }
    }

    fun getTotalQuantityByPharmaIdAndStorageIdAndBatchNumberAndDocRef(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
        docRef: UUID? = null,
    ): Double {
        return storageStockQuantityRepository.getTotalQuantityByPharmaIdAndStorageIdAndBatchNumberAndDocRef(
            pharmaId,
            storageId,
            batchNumber,
            docRef
        )
    }

    fun getBatchesOrdered(search: SearchBatchOrdered): List<StorageStockQuantity> {
        return storageStockQuantityRepository.getBatchesOrdered(search)
    }

    fun minusStockQuantity(
        storageId: UUID,
        pharmaId: UUID,
        batchNumber: String,
        docRef: UUID,
        subtrahend: Double,
    ): StorageStockQuantity {
        return storageStockQuantityRepository.findFirstByStorageIdAndPharmaIdAndBatchNumberAndDocRef(
            storageId = storageId,
            pharmaId = pharmaId,
            batchNumber = batchNumber,
            docRef = docRef
        )?.run {
            if (quantity!! < subtrahend) {
                throw StorageStockQuantityNotEnoughException("notEnough", "Not enough quantity pharma")
            }
            quantity = quantity!! - subtrahend
            storageStockQuantityRepository.save(this)
        } ?: throw StorageStockQuantityNotFoundException("notFound", "Storage stock quantity not found")
    }

    //Cộng thẳng vào tồn kho, nếu không có sẽ tạo mới
    fun plusStockQuantity(
        storageId: UUID,
        pharmaId: UUID,
        batchNumber: String,
        docRef: UUID,
        augment: Double,
    ): StorageStockQuantity {

        val stockQuantity = storageStockQuantityRepository
            .findFirstByStorageIdAndPharmaIdAndBatchNumberAndDocRef(
                storageId = storageId,
                pharmaId = pharmaId,
                batchNumber = batchNumber,
                docRef = docRef
            )

        return if (stockQuantity != null) {
            stockQuantity.quantity = (stockQuantity.quantity ?: 0.0) + augment
            stockQuantity
        } else {
            //Tìm detail trong phiếu nhập cũ để lấy lại thông tin

            val detail = stockDocumentDetailRepository.findByPsdIdAndBatchNumberAndPharmaId(
                docRef,
                batchNumber,
                pharmaId,
            )
            StorageStockQuantity(
                storageId = storageId,
                pharmaId = pharmaId,
                batchNumber = batchNumber,
                pricePurchase = detail.pricePurchase,
                priceCost = detail.priceCost,
                priceSell = detail.priceSell,
                docRef = docRef,
                docDate = detail.docReceiptDate,
                expireDate = detail.expireDate,
                quantity = augment
            )
        }.also {
            storageStockQuantityRepository.save(it)
        }
    }


    fun searchStockSummary(search: SearchStorageStockQuantity, pageable: Pageable): Page<StorageStockQuantitySummary> {
        return storageStockQuantityRepository.searchStockSummary(search, pageable)
    }

    fun searchStockDetail(search: SearchStorageStockQuantity, pageable: Pageable): Page<StorageStockQuantitySummary> {
        return storageStockQuantityRepository.searchStockSummaryDetail(search, pageable)
    }

    fun exportSearchStockSummary(search: SearchStorageStockQuantity): ByteArray {
        val result = searchStockSummary(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "stockSummaryQuantity.xlsx",
            map,
        )
    }

    fun exportSearchStockDetail(search: SearchStorageStockQuantity): ByteArray {
        val result = searchStockDetail(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "stockDetailQuantity.xlsx",
            map,
        )
    }

    private fun safeKeyPart(value: Any?): String {
        return value?.toString()?.trim() ?: ""
    }

    fun updateStorageStockQuantity(requests: List<StorageStockQuantityFeignRequest>) {
        if (requests.isEmpty()) return

        val storageIds = mutableSetOf<UUID>()
        val pharmaIds = mutableSetOf<UUID>()
        val docRefs = mutableSetOf<UUID>()
        val batchNumbers = mutableSetOf<String>()

        for (req in requests) {
            req.storageId?.let { storageIds.add(it) }
            req.pharmaId?.let { pharmaIds.add(it) }
            req.docRef?.let { docRefs.add(it) }
            req.batchNumber?.let { batchNumbers.add(it) }
        }

        val storageIdList = storageIds.toList()
        val pharmaIdList = pharmaIds.toList()
        val docRefList = docRefs.toList()
        val batchNumberList = batchNumbers.toList()

        val candidateRecords = storageStockQuantityRepository.getStorageStockQuantityList(
            storageIdList, pharmaIdList, docRefList, batchNumberList
        )

        val wantedKeys = requests.map { req ->
            "${safeKeyPart(req.storageId)}_" +
                    "${safeKeyPart(req.pharmaId)}_" +
                    "${safeKeyPart(req.batchNumber)}_" +
                    "${safeKeyPart(req.docRef)}"
        }.toSet()

        val existingRecords = candidateRecords.filter { entity ->
            val key = "${safeKeyPart(entity.storageId)}_" +
                    "${safeKeyPart(entity.pharmaId)}_" +
                    "${safeKeyPart(entity.batchNumber)}_" +
                    "${safeKeyPart(entity.docRef)}"
            key in wantedKeys
        }

        val existingMap = existingRecords.associateBy {
            "${safeKeyPart(it.storageId)}_" +
                    "${safeKeyPart(it.pharmaId)}_" +
                    "${safeKeyPart(it.batchNumber)}_" +
                    "${safeKeyPart(it.docRef)}"
        }

        val toSave = requests.map { req ->
            val key = "${safeKeyPart(req.storageId)}_" +
                    "${safeKeyPart(req.pharmaId)}_" +
                    "${safeKeyPart(req.batchNumber)}_" +
                    "${safeKeyPart(req.docRef)}"
            val entity = existingMap[key] ?: StorageStockQuantity(
                storageId = req.storageId,
                pharmaId = req.pharmaId,
                batchNumber = req.batchNumber,
                docRef = req.docRef,
                pricePurchase = req.pricePurchase,
                priceCost = req.priceCost,
                priceSell = req.priceSell,
                expireDate = req.expireDate,
                docDate = req.docDate
            )
            req.quantity?.let { entity.quantity = it }
            entity
        }
        storageStockQuantityRepository.saveAll(toSave)
    }

    fun findPharmaRemainStorage(keyword: String?, storageId: UUID, remain: Boolean) =
        storageStockQuantityRepository.findPharmaRemainStorage(StringFormat.addWildcards(keyword), storageId, remain)

    fun getAllByStorageIdAndPharmaIds(request: GetAllByStorageAndPharmaIdsRequest): List<StorageStockQuantity> {
        return storageStockQuantityRepository.getAllByStorageIdAndPharmaIds(request)
    }
}