package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.constant.PresType
import vn.vietlife.pharmaservice.business.pharma.dto.request.*
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import vn.vietlife.pharmaservice.business.pharma.service.StockDocumentService
import vn.vietlife.pharmaservice.business.pharma.service.StockPresService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-document/prescriptions")
class StockDocumentPresController(
    private val stockPresService: StockPresService,
    private val stockDocumentService: StockDocumentService,
) {

    @GetMapping
    fun search(search: SearchStockDocumentPresDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockPresService.search(search, pageable))
    }

    @GetMapping("/pending-preses")
    fun searchPendingPreses(search: SearchStockDocumentPresDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockPresService.searchPending(search, pageable))
    }

    @GetMapping("/dispensed-preses")
    fun searchDispensePreses(search: SearchStockDocumentPresDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockPresService.searchDispense(search, pageable))
    }

    @GetMapping("/declined-preses")
    fun searchDeclined(search: SearchStockDocumentPresDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockPresService.searchDeclined(search, pageable))
    }

    @GetMapping("/search-patients")
    fun searchByPatient(search: PresPatientSearchRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockPresService.searchByPatient(search, pageable))
    }

    @GetMapping("/find-pres-ids")
    fun findPresIds(@RequestParam patientId: Long, @RequestParam type: PresType): BaseResponse {
        return BaseResponse(stockPresService.searchByPatientId(patientId, type))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockPresService.getPresById(id))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: Long, @RequestParam type: PresType): BaseResponse {
        return BaseResponse(stockPresService.getByIdDetail(id, type))
    }

    @PostMapping
    fun create(model: StockDocumentPres): BaseResponse {
        return BaseResponse(stockPresService.create(model))
    }

    //Tao chung tu tạm
    @PostMapping("/temp")
    fun createTemp(@RequestBody model: StockDocumentRetailRequestDTO): BaseResponse {
        return BaseResponse(stockPresService.createTempStockDocument(model))
    }

    //Them thuoc vao chung tu
    @PostMapping("/add-medicine")
    fun addMedicine(@RequestBody detail: StockDocumentPatientRequestDTO): BaseResponse {
        return BaseResponse(stockPresService.createPresDetail(detail))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, model: StockDocumentPres): BaseResponse {
        return BaseResponse(stockPresService.update(id, model))
    }

    @PostMapping("/export")
    fun export(@RequestBody body: ExportPresRequestDTO): BaseResponse {
        return BaseResponse(stockPresService.export(body))
    }

    @PostMapping("/declined")
    fun declined(@RequestBody body: ExportPresRequestDTO): BaseResponse {
        return BaseResponse(stockPresService.declined(body))
    }

    @PostMapping("/un-declined")
    fun unDeclined(@RequestBody body: ExportPresRequestDTO): BaseResponse {
        return BaseResponse(stockPresService.unDeclined(body))
    }

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockDocumentService.delete(id))
    }

}