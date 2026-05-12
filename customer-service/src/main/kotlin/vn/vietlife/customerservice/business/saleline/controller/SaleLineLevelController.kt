package vn.vietlife.customerservice.business.saleline.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.saleline.service.SaleLineLevelService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/sale-line-level")
class SaleLineLevelController(
    private val saleLineTypeService: SaleLineLevelService
) {

    @GetMapping
    fun search() = BaseResponse(saleLineTypeService.getSaleLineLevelList())

}