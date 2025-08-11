package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.constant.PresType
import vn.vietlife.pharmaservice.business.pharma.dto.request.ExportPresRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentPatientRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentRetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import vn.vietlife.pharmaservice.business.pharma.service.StockDocumentPresService
import vn.vietlife.pharmaservice.business.pharma.service.StockDocumentService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-document/prescriptions")
class StockDocumentPresController(
    private val stockDocumentPresService: StockDocumentPresService,
    private val stockDocumentService: StockDocumentService
) {

    @GetMapping
    fun search(search: SearchStockDocumentPresDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentPresService.search(search, pageable))
    }

    @GetMapping("/pending-preses")
    fun searchPendingPreses(search: SearchStockDocumentPresDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentPresService.searchPending(search, pageable))
    }

    @GetMapping("/dispensed-preses")
    fun searchDispensePreses(search: SearchStockDocumentPresDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentPresService.searchDispense(search, pageable))
    }

    @GetMapping("/declined-preses")
    fun searchDeclined(search: SearchStockDocumentPresDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentPresService.searchDeclined(search, pageable))
    }

    @GetMapping("/search-patients")
    fun searchByPatient(search: PresPatientSearchRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentPresService.searchByPatient(search, pageable))
    }

    @GetMapping("/find-pres-ids")
    fun findPresIds(@RequestParam patientId: UUID, @RequestParam type: PresType): BaseResponse {
        return BaseResponse(stockDocumentPresService.searchByPatientId(patientId, type))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDocumentPresService.getPresById(id))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID, @RequestParam type: PresType): BaseResponse {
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
    fun update(@PathVariable id: UUID, model: StockDocumentPres): BaseResponse {
        return BaseResponse(stockDocumentPresService.update(id, model))
    }

    @PostMapping("/export")
    fun export(@RequestBody body: ExportPresRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentPresService.export(body))
    }

    @PostMapping("/declined")
    fun declined(@RequestBody body: ExportPresRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentPresService.declined(body))
    }

    @PostMapping("/un-declined")
    fun unDeclined(@RequestBody body: ExportPresRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentPresService.unDeclined(body))
    }

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDocumentService.delete(id))
    }

}