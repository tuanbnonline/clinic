package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.CustomerPriceServicePharma
import vn.vietlife.adminservice.business.category.dto.request.SearchCustomerTypePriceRequest
import vn.vietlife.adminservice.business.category.service.CustomerPriceServicePharmaService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/customer-type")
class CustomerPriceServicePharmaController(
    private val customerPriceServicePharmaService: CustomerPriceServicePharmaService
) {
    @GetMapping("price-type")
    fun getCustomerPrices() = BaseResponse(customerPriceServicePharmaService.getCustomerPrices())

    @PostMapping("{customerType}/price-type")
    fun saveCustomerPrices(
        @PathVariable customerType: Long,
        @RequestBody customerPrices: List<CustomerPriceServicePharma>
    ) =
        BaseResponse(customerPriceServicePharmaService.saveCustomerPrices(customerType, customerPrices))

    @GetMapping("search-all")
    fun searchPriceType(search: SearchCustomerTypePriceRequest): BaseResponse {
        return BaseResponse(customerPriceServicePharmaService.searchAll(search))
    }
}