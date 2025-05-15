package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.pharma.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.constant.PresType
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentPatientRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentRetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import vn.vietlife.pharmaservice.business.pharma.service.StockDocumentPresService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-document/prescriptions")
class StockDocumentPresController(
    private val stockDocumentPresService: StockDocumentPresService
) {

    @GetMapping
    fun search(search: SearchStockDocumentPresDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentPresService.search(search, pageable))
    }

    @GetMapping("/pending-preses")
    fun searchPendingPreses(search: SearchStockDocumentPresDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentPresService.searchPending(search, pageable))
    }

    @GetMapping("/search-patients")
    fun searchByPatient(search: PresPatientSearchRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentPresService.searchByPatient(search, pageable))
    }

    @GetMapping("/find-pres-ids")
    fun findPresIds(@RequestParam patientId: Long, @RequestParam type: PresType): BaseResponse {
        return BaseResponse(stockDocumentPresService.searchByPatientId(patientId, type))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockDocumentPresService.getById(id))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: Long, @RequestParam type: PresType): BaseResponse {
        return BaseResponse(stockDocumentPresService.getByIdDetail(id, type))
    }

    @PostMapping
    fun create(model: StockDocumentPres): BaseResponse {
        return BaseResponse(stockDocumentPresService.create(model))
    }

    //Tao chung tu tạm
    @PostMapping("/temp")
    fun createTemp(@RequestBody model: StockDocumentRetailRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentPresService.createTempStockDocument(model))
    }

    //Them thuoc vao chung tu
    @PostMapping("/add-medicine")
    fun addMedicine(@RequestBody detail: StockDocumentPatientRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentPresService.createPresDetail(detail))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, model: StockDocumentPres): BaseResponse {
        return BaseResponse(stockDocumentPresService.update(id, model))
    }

}