package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.ReceiptBookRequest
import vn.vietlife.adminservice.business.category.dto.request.ReceiptBookSearchModel
import vn.vietlife.adminservice.business.category.service.impl.ReceiptBookService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/receipt-book")
class ReceiptBookController(
    private val receiptBookService: ReceiptBookService
) {

    @PostMapping("create-or-update")
    fun createOrUpdate(
        @RequestBody request: ReceiptBookRequest,
    ): BaseResponse {
        return BaseResponse(receiptBookService.createOrUpdate(request))
    }

    @GetMapping("search")
    fun search(
        searchModel: ReceiptBookSearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ): BaseResponse {
        return BaseResponse(receiptBookService.search(searchModel, pageable))
    }
}