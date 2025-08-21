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
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPatientDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPatient
import vn.vietlife.pharmaservice.business.pharma.service.StockDocumentPatientService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-document-patients")
class StockDocumentPatientController(
    private val stockDocumentPatientService: StockDocumentPatientService
) {

    @GetMapping
    fun search(search: SearchStockDocumentPatientDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentPatientService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDocumentPatientService.getByIdMoreDetail(id))
    }

    @PostMapping
    fun create(@RequestBody model: StockDocumentPatient): BaseResponse {
        return BaseResponse(stockDocumentPatientService.create(model))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody model: StockDocumentPatient): BaseResponse {
        return BaseResponse(stockDocumentPatientService.update(id, model))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDocumentPatientService.delete(id))
    }

}