package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.StoragePeriodBeginningRequestDTO
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.adminservice.constant.STORAGE_PERIOD_BEGINNING
import vn.vietlife.utils.payload.BaseResponse
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.adminservice.business.category.dto.request.SearchStoragePeriodBeginningRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.StoragePeriodBeginningService
import java.util.UUID

@RestController
@RequestMapping("$ENDPOINT_PREFIX$STORAGE_PERIOD_BEGINNING")
class StoragePeriodBeginningController(
    private val storagePeriodBeginningService: StoragePeriodBeginningService,
) {

    @GetMapping("/search")
    fun search(searchModel: SearchStoragePeriodBeginningRequestDTO, pageable: Pageable) =
        BaseResponse(storagePeriodBeginningService.search(searchModel, pageable))

    @PostMapping
    fun create(@RequestBody storagePeriodBeginningRequestDTOList: List<StoragePeriodBeginningRequestDTO>) =
        BaseResponse(storagePeriodBeginningService.create(storagePeriodBeginningRequestDTOList))

    @PutMapping("/status/confirmed")
    fun confirmed(@RequestBody storagePeriodBeginningRequestDTOList: List<StoragePeriodBeginningRequestDTO>) =
         BaseResponse(storagePeriodBeginningService.confirmed(storagePeriodBeginningRequestDTOList))

    @PutMapping("/status/not-confirmed")
    fun notConfirmed(@RequestBody storagePeriodBeginningRequestDTOList: List<StoragePeriodBeginningRequestDTO>) =
        BaseResponse(storagePeriodBeginningService.notConfirmed(storagePeriodBeginningRequestDTOList))

    @PostMapping("/import-excel/{storageId}/{storagePeriodId}")
    fun importStoragePeriodBeginningTemplate(@RequestPart file: MultipartFile, @PathVariable storageId: UUID) =
        BaseResponse(storagePeriodBeginningService.importExcel(file, storageId))

    @GetMapping("/storage/{storageId}")
    fun getByStorageId(@PathVariable storageId: UUID) =
        BaseResponse(storagePeriodBeginningService.getByStorageId(storageId))

    @GetMapping("/stock-period-validate/{storageId}/{stockPeriodId}")
    fun validateStockPeriod(@PathVariable storageId: UUID,
                                 @PathVariable stockPeriodId: UUID) =
        BaseResponse(storagePeriodBeginningService.validateStockPeriod(storageId, stockPeriodId))

    @GetMapping("/import/template")
    fun downloadImportTemplate(searchModel: SearchStoragePeriodBeginningRequestDTO): ByteArray? {
        return storagePeriodBeginningService.downloadImportTemplate(searchModel)
    }

    @PostMapping("/import/template")
    fun importFromTemplate(@RequestPart file: MultipartFile) =
        BaseResponse(storagePeriodBeginningService.importFromTemplate(file))

}