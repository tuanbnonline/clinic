package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.entity.PharmaPriceRate
import vn.vietlife.adminservice.business.category.service.impl.PharmaPriceRateService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import java.math.BigDecimal

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/pharma-price-rate")
class PharmaPriceRateController(
    private var pharmaPriceRateService: PharmaPriceRateService,
) {
    @GetMapping("by-type-and-group")
    fun getByTypeIdAndGroupId(@RequestParam typeId: Long, @RequestParam groupId: Long?): PharmaPriceRate {
        return pharmaPriceRateService.getPharmaPriceRateByTypeIdAndGroupId(typeId, groupId)
    }

    @GetMapping("by-pharma-and-price")
    fun getPharmaPriceRateByPharma(@RequestParam pharmaId: Long, @RequestParam price: BigDecimal): PharmaPriceRate? {
        return pharmaPriceRateService.getByPharmaId(pharmaId, price)
    }
}