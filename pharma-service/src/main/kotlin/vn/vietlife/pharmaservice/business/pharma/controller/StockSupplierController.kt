package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockSupplier.SearchStockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockSupplier.StockSupplierRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockSupplierService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-supplier")
class StockSupplierController(
    private val stockSupplierService: StockSupplierService,
) {
    @GetMapping
    fun search(search: SearchStockSupplierRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(stockSupplierService.searchStockSuppliers(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockSupplierService.getById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockSupplierService.getByIdDetail(id))
    }

    @PostMapping
    fun create(@RequestBody body: StockSupplierRequest): BaseResponse {
        return BaseResponse(stockSupplierService.createStockSupplier(body))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody body: StockSupplierRequest): BaseResponse {
        return BaseResponse(stockSupplierService.updateStockSupplier(id, body))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockSupplierService.delete(id))
    }


}