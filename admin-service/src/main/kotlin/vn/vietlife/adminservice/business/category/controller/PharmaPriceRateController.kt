package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.PharmaPriceRateService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.math.BigDecimal
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/pharma-price-rate")
class PharmaPriceRateController(
    private var pharmaPriceRateService: PharmaPriceRateService,
) {
    @GetMapping("by-type-and-group")
    fun getByTypeIdAndGroupId(@RequestParam typeId: UUID, @RequestParam groupId: UUID?): BaseResponse {
        return BaseResponse(pharmaPriceRateService.getPharmaPriceRateByTypeIdAndGroupId(typeId, groupId))
    }

    @GetMapping("by-pharma-and-price")
    fun getPharmaPriceRateByPharma(@RequestParam pharmaId: UUID, @RequestParam price: BigDecimal): BaseResponse {
        return BaseResponse(pharmaPriceRateService.getByPharmaId(pharmaId, price))
    }
}