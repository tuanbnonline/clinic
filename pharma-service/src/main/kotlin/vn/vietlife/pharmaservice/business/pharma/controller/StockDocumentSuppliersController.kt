package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.pharma.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentDetailDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentDetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.service.StockDocumentSupplierService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-document-detail/suppliers")
class StockDocumentSuppliersController(
    private val stockDocumentSupplierService: StockDocumentSupplierService
) {
    @GetMapping
    fun search(search: SearchStockDocumentDetailDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentSupplierService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockDocumentSupplierService.getById(id))
    }

    @PostMapping
    fun create(@RequestBody body: StockDocumentDetailRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentSupplierService.create(body))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody body: StockDocumentDetailRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentSupplierService.update(id, body))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockDocumentSupplierService.delete(id))
    }
}