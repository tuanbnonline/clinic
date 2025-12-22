package vn.vietlife.reportservice.customerlookup.purchasemedicine.controller

import org.springframework.core.io.ByteArrayResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.customerlookup.purchasemedicine.dto.request.PurchaseMedicineSearchRequest
import vn.vietlife.reportservice.customerlookup.purchasemedicine.service.PurchaseMedicineService
import vn.vietlife.utils.payload.BaseResponse

@RestController("customerLookupPurchaseMedicineController")
@RequestMapping("/api/v1/report/customer/lookup/purchase-medicine")
class PurchaseMedicineController(val purchaseMedicineService: PurchaseMedicineService) {

    @GetMapping()
    fun purchaseMedicineSearch(searchModel: PurchaseMedicineSearchRequest, pageable: Pageable) =
        BaseResponse(purchaseMedicineService.purchaseMedicineSearch(searchModel.normalize(), pageable))

    @GetMapping("/export")
    fun purchaseMedicineExport(
        searchModel: PurchaseMedicineSearchRequest,
    ): ResponseEntity<Resource> {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION)
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(ByteArrayResource(purchaseMedicineService.purchaseMedicineExport(searchModel.normalize())))
    }
}
