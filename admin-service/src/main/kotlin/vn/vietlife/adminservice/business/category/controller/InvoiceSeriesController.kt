package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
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
    ) = BaseResponse(InvoiceSeriesService.createOrUpdate(request))

    @GetMapping("search")
    fun search(
        searchModel: InvoiceSeriesSearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(InvoiceSeriesService.search(searchModel, pageable))
}