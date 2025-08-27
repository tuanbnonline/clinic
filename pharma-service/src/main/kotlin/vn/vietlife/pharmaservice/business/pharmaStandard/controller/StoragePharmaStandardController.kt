package vn.vietlife.pharmaservice.business.pharmaStandard.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.SearchStoragePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.StoragePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.service.StoragePharmaStandardService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*


@RestController
@RequestMapping("/api/v1/storage-pharma-standard")
class StoragePharmaStandardController(
    private val storagePharmaStandardService: StoragePharmaStandardService,
) {
    @PostMapping
    fun createStoragePharmaStandard(@Validated @RequestBody body: StoragePharmaStandardRequest): BaseResponse {
        return BaseResponse(storagePharmaStandardService.createStoragePharmaStandard(body))
    }

    @PutMapping("/{id}")
    fun updateStoragePharmaStandard(
        @PathVariable id: UUID,
        @Validated @RequestBody body: StoragePharmaStandardRequest,
    ): BaseResponse {
        return BaseResponse(storagePharmaStandardService.updateStoragePharmaStandard(id, body))
    }

    @DeleteMapping("/{id}")
    fun deleteStoragePharmaStandard(
        @PathVariable id: UUID,
    ): BaseResponse {
        return BaseResponse(storagePharmaStandardService.deleteStoragePharmaStandard(id))
    }

    @GetMapping
    fun search(search: SearchStoragePharmaStandardRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(storagePharmaStandardService.search(search, pageable))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(storagePharmaStandardService.getByIdDetail(id))
    }
}