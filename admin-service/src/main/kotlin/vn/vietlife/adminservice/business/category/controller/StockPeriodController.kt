package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.StockPeriodService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-periods")
class StockPeriodController(
    private val stockPeriodService: StockPeriodService,
) {

    @GetMapping
    fun getStockPeriods(): BaseResponse {
        return BaseResponse(stockPeriodService.getStockPeriod())
    }
}