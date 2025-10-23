package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesRequest
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesSearchModel
import vn.vietlife.adminservice.business.category.service.impl.InvoiceSeriesService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/receipt-book")
class InvoiceSeriesController(
    private val InvoiceSeriesService: InvoiceSeriesService
) {

    @PostMapping("create-or-update")
    fun createOrUpdate(
        @RequestBody request: InvoiceSeriesRequest,
    ): BaseResponse {
        return BaseResponse(InvoiceSeriesService.createOrUpdate(request))
    }

    @GetMapping("search")
    fun search(
        searchModel: InvoiceSeriesSearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ): BaseResponse {
        return BaseResponse(InvoiceSeriesService.search(searchModel, pageable))
    }
}