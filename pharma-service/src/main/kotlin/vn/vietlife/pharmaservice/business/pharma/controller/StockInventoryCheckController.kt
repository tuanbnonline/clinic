package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockinventorycheck.SearchStockInventoryCheckRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockInventoryCheckService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-inventory-check")
class StockInventoryCheckController(
    private val stockInventoryCheckService: StockInventoryCheckService,
) {
    @GetMapping
    fun search(search: SearchStockInventoryCheckRequest, pageable: Pageable) =
        BaseResponse(stockInventoryCheckService.searchStockInventoryCheck(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockInventoryCheckService.getById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(stockInventoryCheckService.getByIdDetail(id))

}