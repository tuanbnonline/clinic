package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocksupplier.SearchStockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocksupplier.StockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockSupplierService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-supplier")
class StockSupplierController(
    private val stockSupplierService: StockSupplierService,
) {
    @GetMapping
    fun search(search: SearchStockSupplierRequest, pageable: Pageable) =
        BaseResponse(stockSupplierService.searchStockSuppliers(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockSupplierService.getById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(stockSupplierService.getByIdDetail(id))

    @PostMapping
    fun create(@RequestBody @Validated body: StockSupplierRequest) =
        BaseResponse(stockSupplierService.createStockSupplier(body))

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody @Validated body: StockSupplierRequest) =
        BaseResponse(stockSupplierService.updateStockSupplier(id, body))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID) = BaseResponse(stockSupplierService.delete(id))

    @PostMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID) =
        BaseResponse(stockSupplierService.completed(id))

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID) =
        BaseResponse(stockSupplierService.cancel(id))


    @GetMapping("/pharma-latest-supply")
    fun getPharmaLatestSupply(pharmaId: UUID) = BaseResponse(stockSupplierService.getPharmaLatestSupply(pharmaId))
}