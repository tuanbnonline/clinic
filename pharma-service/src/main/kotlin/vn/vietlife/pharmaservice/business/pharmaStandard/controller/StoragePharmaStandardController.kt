package vn.vietlife.pharmaservice.business.pharmaStandard.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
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
    fun createStoragePharmaStandard(@Validated @RequestBody body: StoragePharmaStandardRequest) =
        BaseResponse(storagePharmaStandardService.createStoragePharmaStandard(body))

    @PutMapping("/{id}")
    fun updateStoragePharmaStandard(
        @PathVariable id: UUID,
        @Validated @RequestBody body: StoragePharmaStandardRequest,
    ) = BaseResponse(storagePharmaStandardService.updateStoragePharmaStandard(id, body))

    @DeleteMapping("/{id}")
    fun deleteStoragePharmaStandard(
        @PathVariable id: UUID,
    ) = BaseResponse(storagePharmaStandardService.deleteStoragePharmaStandard(id))

    @GetMapping
    fun search(search: SearchStoragePharmaStandardRequest, pageable: Pageable) =
        BaseResponse(storagePharmaStandardService.search(search, pageable))

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(storagePharmaStandardService.getByIdDetail(id))
}