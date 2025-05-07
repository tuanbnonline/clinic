package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.pharma.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import vn.vietlife.pharmaservice.business.pharma.service.StockDocumentPatientService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-document-patients")
class StockDocumentPatientController(
    private val stockDocumentPatientService: StockDocumentPatientService
) {

    @GetMapping
    fun search(search: SearchStockDocumentPatientDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentPatientService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockDocumentPatientService.getByIdMoreDetail(id))
    }

    @PostMapping
    fun create(@RequestBody model: StockDocumentPatient): BaseResponse {
        return BaseResponse(stockDocumentPatientService.create(model))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody model: StockDocumentPatient): BaseResponse {
        return BaseResponse(stockDocumentPatientService.update(id, model))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockDocumentPatientService.delete(id))
    }

}