package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.PresType
import vn.vietlife.pharmaservice.business.pharma.dto.request.DispensePresRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockPres.*
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import vn.vietlife.pharmaservice.business.pharma.service.StockPresService
import vn.vietlife.utils.feign.dto.request.ExamPrescriptionFeignRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/stock-pres")
class StockPresController(
    private val stockPresService: StockPresService,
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
    fun findPresIds(@RequestParam patientId: UUID, @RequestParam type: PresType): BaseResponse {
        return BaseResponse(stockPresService.searchByPatientId(patientId, type))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockPresService.getPresById(id))
    }

    @GetMapping("/{id}/detail")
    fun getDetailById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockPresService.getDetailById(id))
    }

    @GetMapping("/{id}/detail-items")
    fun getDetailItemsById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockPresService.getPresItemsByPsdId(id))
    }


    @PostMapping
    fun create(model: StockDocumentPres): BaseResponse {
        return BaseResponse(stockPresService.create(model))
    }

    //Tao chung tu tạm
//    @PostMapping("/temp")
//    fun createTemp(@RequestBody model: StockDocumentRetailRequestDTO): BaseResponse {
//        return BaseResponse(stockPresService.createTempStockDocument(model))
//    }

    @PostMapping("/create-retail")
    fun createRetailPres(@RequestBody request: StockDocumentRetailRequestDTO): BaseResponse {
        return BaseResponse(stockPresService.createRetailPres(request))
    }

    //Them thuoc vao chung tu
    @PostMapping("/add-medicine")
    fun addMedicine(@RequestBody @Validated detail: StockPresDetailItemRequest): BaseResponse {
        return BaseResponse(stockPresService.addMedicine(detail))
    }

    //Xoa thuoc khoi chung tu
    @PostMapping("/delete-medicine")
    fun deleteMedicine(@RequestBody detail: StockPresDetailItemRequest): BaseResponse {
        return BaseResponse(stockPresService.deleteMedicine(detail))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, model: StockDocumentPres): BaseResponse {
        return BaseResponse(stockPresService.update(id, model))
    }

//    @PostMapping("/dispense")
//    fun dispense(@RequestBody body: DispensePresRequestDTO): BaseResponse {
//        return BaseResponse(stockPresService.dispense(body))
//    }

    @PostMapping("/declined")
    fun declined(@RequestBody body: DispensePresRequestDTO): BaseResponse {
        return BaseResponse(stockPresService.declined(body))
    }

    @PostMapping("/un-declined")
    fun unDeclined(@RequestBody body: DispensePresRequestDTO): BaseResponse {
        return BaseResponse(stockPresService.unDeclined(body))
    }

    //Tao stock document/stock document detail/... tu don thuoc bac sy ke
    @PostMapping("/create-stock-by-pres")
    fun createStockByPres(@RequestBody body: ExamPrescriptionFeignRequest): BaseResponse {
        return BaseResponse(stockPresService.createStockByPres(body))
    }

    @PostMapping("/pay")
    fun pay(@RequestBody request: PayPresRequest): BaseResponse {
        return BaseResponse(stockPresService.payPresById(request))
    }

    @GetMapping("/pay")
    fun getPayInfo(@RequestParam psdIds: List<UUID>): BaseResponse {
        return BaseResponse(stockPresService.getPayInfo(psdIds = psdIds))
    }

    @PostMapping("/dispense")
    fun dispense(@RequestBody body: DispensePresRequest): BaseResponse {
        return BaseResponse(stockPresService.dispensePresByIds(body))
    }

    @PostMapping("/create-stock-for-pres")
    fun createStockDocumentForPres(@RequestBody request: ExamPrescriptionFeignRequest) =
        BaseResponse(stockPresService.createStockDocumentForPres(request))


    @DeleteMapping("/delete-stock-for-pres/{presId}")
    fun deleteStockDocumentForPres(@PathVariable presId: UUID) =
        BaseResponse(stockPresService.deleteStockDocumentForPres(presId))


    @PostMapping("/add-pharma-to-pres")
    fun addNewPharmaToPres(@RequestBody request: List<AddNewPharmaToPresRequest>) =
        BaseResponse(stockPresService.addNewPharmaToPres(request))

    @DeleteMapping("/delete-pharma-from-pres")
    fun deletePharmaFromPres(@RequestBody request: DeletePharmaFromPresRequest) =
        BaseResponse(stockPresService.deletePharmaFromPres(request))

}