package vn.vietlife.pharmaservice.business.inventorycheck.controller

import org.springframework.data.domain.Pageable
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.AdjustRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.InventoryCheckRequest
import vn.vietlife.pharmaservice.business.inventorycheck.dto.request.SearchInventoryCheckRequest
import vn.vietlife.pharmaservice.business.inventorycheck.service.InventoryCheckService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/inventory-checks")
class InventoryCheckController(
    private val inventoryCheckService: InventoryCheckService,
) {

    @GetMapping
    fun searchInventoryCheck(search: SearchInventoryCheckRequest, pageable: Pageable) = BaseResponse(
        inventoryCheckService.search(search, pageable),
    )

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(
        inventoryCheckService.getById(id),
    )

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(
        inventoryCheckService.getByIdDetail(id),
    )

    @PostMapping
    fun createInventoryCheck(
        @RequestPart request: InventoryCheckRequest,
        @RequestPart("file", required = false) file: MultipartFile?,
    ) = BaseResponse(
        inventoryCheckService.create(request, file),
    )

    @PutMapping("/{id}")
    fun updateInventoryCheck(
        @PathVariable id: UUID,
        @RequestPart request: InventoryCheckRequest,
        @RequestPart(required = false) file: MultipartFile?,
        @RequestPart(required = false) deleteFile: Boolean = false,

        ) = BaseResponse(
        inventoryCheckService.update(id, request, file, deleteFile),
    )

    @DeleteMapping("/{id}")
    fun deleteInventoryCheck(
        @PathVariable id: UUID,
    ) = BaseResponse(
        inventoryCheckService.deleteById(id),
    )

    @GetMapping("/{id}/detail-increase")
    fun detailIncrease(@PathVariable id: UUID) = BaseResponse(
        inventoryCheckService.detailIncrease(id),
    )

    @GetMapping("/{id}/detail-decrease")
    fun detailDecrease(@PathVariable id: UUID) = BaseResponse(
        inventoryCheckService.detailDecrease(id),
    )

    @PatchMapping("/{id}/start-check")
    fun startInventoryCheck(@PathVariable id: UUID) = BaseResponse(inventoryCheckService.startInventoryCheck(id))

    @PatchMapping("/{id}/complete-check")
    fun completeInventoryCheck(@PathVariable id: UUID) = BaseResponse(inventoryCheckService.completeInventoryCheck(id))


    @PostMapping("/{id}/adjust-increase")
    fun adjustIncrease(@PathVariable id: UUID, @RequestBody request: AdjustRequest) =
        BaseResponse(data = inventoryCheckService.adjustIncrease(id, request))

    @PostMapping("/{id}/adjust-decrease")
    fun adjustDecrease(@PathVariable id: UUID, @RequestBody request: AdjustRequest) =
        BaseResponse(data = inventoryCheckService.adjustDecrease(id, request))

    @GetMapping("/{id}/storage-stock")
    fun getStorageDetailDetailByInventoryCheckId(@PathVariable id: UUID) =
        BaseResponse(data = inventoryCheckService.searchDetailByInventoryCheckId(id))

}