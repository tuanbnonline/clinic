package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchOrdered
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchBatchesWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchPharmaWithRemainDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity.GetAllByStorageAndPharmaIdsRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity.PlusStockQuantityRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity.SearchStorageStockQuantity
import vn.vietlife.pharmaservice.business.pharma.service.StoragePeriodBeginningService
import vn.vietlife.pharmaservice.business.pharma.service.StorageStockBookingService
import vn.vietlife.pharmaservice.business.pharma.service.StorageStockQuantityService
import vn.vietlife.utils.feign.dto.request.StorageBatchUsed
import vn.vietlife.utils.feign.dto.request.pharma.StorageStockQuantityFeignRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-quantities")
class StorageStockQuantityController(
    private val storageStockQuantityService: StorageStockQuantityService,
    private val storageStockBookingService: StorageStockBookingService,
    private val storagePeriodBeginningService: StoragePeriodBeginningService,
) {

    @GetMapping
    fun searchPharmaWithRemain(
        search: SearchPharmaWithRemainDTO,
        pageable: Pageable,
    ) = BaseResponse(storageStockQuantityService.searchPharmaWithRemain(search, pageable))

    @GetMapping("/batches")
    fun searchBatchesWithRemain(
        search: SearchBatchesWithRemainDTO,
        pageable: Pageable,
    ) = BaseResponse(storageStockQuantityService.searchBatchesWithRemain(search, pageable))

    @GetMapping("/distribute-pharma")
    fun distributePharma(
        pharmaId: UUID,
        storageId: UUID,
        quantity: Double,
    ) = BaseResponse(
        storageStockBookingService.distributeBatchByPharmaIdAndStorageId(
            pharmaId,
            storageId,
            quantity
        )
    )

    @GetMapping("/pharma-remain")
    fun checkPharmaWithRemain(
        @RequestParam
        pharmaIds: List<UUID>,
        storageId: UUID,
    ) = BaseResponse(storageStockQuantityService.checkPharmaWithRemain(pharmaIds, storageId))

    @GetMapping("/pharma/by-type-storage")
    fun getByPharmaTypeStorage(keyword: String?, pharmaType: UUID, storageId: UUID) =
        BaseResponse(storageStockQuantityService.getByPharmaTypeStorage(keyword, pharmaType, storageId))

    @GetMapping("/pharma/batches")
    fun getPharmaBatchStorage(pharmaId: UUID, storageId: UUID) =
        BaseResponse(storageStockQuantityService.getPharmaBatchStorage(pharmaId, storageId))

    @PostMapping("/remove-used-batch")
    fun removeUsedBatch(
        @RequestBody
        usedBatches: List<StorageBatchUsed>
    ) =
        BaseResponse(storageStockQuantityService.removeBatchEmpty(usedBatches))

    @GetMapping("/batches-ordered")
    fun getBatchesOrdered(
        search: SearchBatchOrdered,
    ) = BaseResponse(storageStockQuantityService.getBatchesOrdered(search))

    @GetMapping("/stock-summary")
    fun getStockSummary(
        search: SearchStorageStockQuantity,
        pageable: Pageable,
    ) = BaseResponse(storageStockQuantityService.searchStockSummary(search, pageable))

    @GetMapping("/export/stock-summary")
    fun getExportStockSummary(
        search: SearchStorageStockQuantity,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(storageStockQuantityService.exportSearchStockSummary(search)))

    }

    @GetMapping("/stock-detail")
    fun getStockSummaryDetail(
        search: SearchStorageStockQuantity,
        pageable: Pageable,
    ) = BaseResponse(storageStockQuantityService.searchStockDetail(search, pageable))

    @GetMapping("/export/stock-detail")
    fun getExportStockDetail(
        search: SearchStorageStockQuantity,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(storageStockQuantityService.exportSearchStockDetail(search)))
    }

    @PutMapping("/storage-period-beginning")
    fun updateStorageStockQuantity(
        @RequestBody
        body: List<StorageStockQuantityFeignRequest>
    ) =
        BaseResponse(storagePeriodBeginningService.updateStorageStockQuantity(body))

    @GetMapping("/pharma-remain-storage")
    fun findPharmaRemainStorage(keyword: String?, storageId: UUID, remain: Boolean) =
        BaseResponse(storageStockQuantityService.findPharmaRemainStorage(keyword, storageId, remain))

    @PostMapping("/get-all-by-storage-and-pharma-ids")
    fun getAllByStorageIdAndPharmaIds(
        @RequestBody
        request: GetAllByStorageAndPharmaIdsRequest
    ) = BaseResponse(
        storageStockQuantityService.getAllByStorageIdAndPharmaIds(request)
    )

    @PostMapping("/plus-stock-quantity")
    fun plusStockQuantity(
        @RequestBody
        request: PlusStockQuantityRequest
    ) = BaseResponse(storageStockQuantityService.plusStockQuantity(request))
}