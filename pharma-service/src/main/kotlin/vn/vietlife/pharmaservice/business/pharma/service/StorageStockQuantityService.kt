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
import vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity.PlusStockQuantityRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity.SearchStorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.dto.response.StorageStockQuantityDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PharmaTypeStorageProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StorageStockQuantityProjection
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StorageStockQuantitySummary
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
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
import java.time.LocalDate
import java.util.*

//Bộ (id phiếu nhập, id dược, id kho, lô) là duy nhất
@Service
@Transactional
class StorageStockQuantityService(
    private val storageStockQuantityRepository: StorageStockQuantityRepository,
    private val stockDocumentDetailRepository: StockDocumentDetailRepository,
    private val stockDocumentService: StockDocumentService,
    private val stockDocumentRepository: StockDocumentRepository,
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

    fun getStorageQuantityByPharmaIdAndStorageId(
        pharmaId: UUID,
        storageId: UUID,
    ): Double {
        return storageStockQuantityRepository.getStockRemainByPharmaIdAndStorageId(
            pharmaId,
            storageId,
        )
    }

    fun getStorageQuantityMinusBookingByPharmaIdAndStorageIdAndBatchNumber(
        pharmaId: UUID,
        storageId: UUID,
        batchNumber: String,
    ): Double {
        return storageStockQuantityRepository.getStorageQuantityMinusBookingByPharmaIdAndStorageIdAndBatchNumber(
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
                    throw StorageStockQuantityNotEnoughException("notEnough", "Không đủ số lượng thuốc")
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
                throw StorageStockQuantityNotEnoughException("notEnough", "Không đủ số lượng thuốc")
            }
            quantity = quantity!! - subtrahend
            storageStockQuantityRepository.save(this)
        } ?: throw StorageStockQuantityNotFoundException("notFound", "Không tìm thấy số lượng tồn kho")
    }

    fun plusStockQuantity(plusStockQuantityRequest: PlusStockQuantityRequest) = plusStockQuantity(
        plusStockQuantityRequest.storageId,
        plusStockQuantityRequest.pharmaId,
        plusStockQuantityRequest.batchNumber,
        plusStockQuantityRequest.docRef,
        plusStockQuantityRequest.augment
    )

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

    fun getOrCreateStockDocumentForPeriodBeginning(code: String, storageId: UUID): StockDocument {
        return stockDocumentRepository.getByCodeAndIsActiveAndIsDeleted(code).firstOrNull()
            ?: stockDocumentRepository.save(
                StockDocument(
                    code = code,
                    date = LocalDate.now(),
                    storageInId = storageId,
                )
            )
    }

    fun updateStorageStockQuantity(requests: List<StorageStockQuantityFeignRequest>): List<StorageStockQuantity?> {
        if (requests.isEmpty()) return emptyList()

        val cachedDocRef = mutableMapOf<String, StockDocument>()
        val entities = mutableListOf<StorageStockQuantity>()
        //Với mỗi item, xem có phiếu nhập chưa, nếu chưa tạo phiếu nhập theo code, để mục đích là rỗng -> Lấy được id, rồi insert vào tồn kho
        //Nếu có phiếu nhập rồi, thì tạo tồn kho luôn,

        requests.forEach { request ->
            //Ktra xem docRef có chưa, chưa có thì tạo
            val stockDocument = cachedDocRef.computeIfAbsent(
                request.docCode
            ) {
                getOrCreateStockDocumentForPeriodBeginning(request.docCode, request.storageId!!)
            }
            //Để insert vào tồn kho thì
            //Với Dược mà đã tồn tại trong kho (pharmaId, batchNumber, storageId, docRef) thì thay đổi số lượng
            //Với dược mà chưa tồn tại trong kho thì tạo mới với các thông tin đã có

            val storageStockQuantity = storageStockQuantityRepository.findByPharmaIdAndStorageIdAndDocRefAndBatchNumber(
                request.pharmaId!!,
                request.storageId!!,
                stockDocument.id!!,
                request.batchNumber!!
            ) ?: StorageStockQuantity(
                storageId = request.storageId,
                pharmaId = request.pharmaId,
                batchNumber = request.batchNumber,
                docRef = request.docRef,
                docDate = stockDocument.date,
                pricePurchase = request.pricePurchase,
                priceCost = request.priceCost,
                priceSell = request.priceSell,
                expireDate = request.expireDate,
            )
            storageStockQuantity.apply {
                quantity = request.quantity
                entities.add(this)
            }
        }
        return storageStockQuantityRepository.saveAll(entities)
    }

    fun findPharmaRemainStorage(keyword: String?, storageId: UUID, remain: Boolean) =
        storageStockQuantityRepository.findPharmaRemainStorage(StringFormat.addWildcards(keyword), storageId, remain)

    fun getAllByStorageIdAndPharmaIds(request: GetAllByStorageAndPharmaIdsRequest): List<StorageStockQuantity> {
        return storageStockQuantityRepository.getAllByStorageIdAndPharmaIds(request)
    }

    fun findByStorageIdAndPharmaIdAndBatchNumberAndDocRef(
        storageId: UUID,
        pharmaId: UUID,
        batchNumber: String,
        docRef: UUID,
    ): StorageStockQuantity? {
        return storageStockQuantityRepository.findFirstByStorageIdAndPharmaIdAndBatchNumberAndDocRef(
            storageId = storageId,
            pharmaId = pharmaId,
            batchNumber = batchNumber,
            docRef = docRef
        )
    }

}