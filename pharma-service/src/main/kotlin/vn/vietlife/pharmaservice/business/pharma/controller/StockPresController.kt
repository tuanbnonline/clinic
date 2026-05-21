package vn.vietlife.pharmaservice.business.pharma.controller

import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.PresType
import vn.vietlife.pharmaservice.business.pharma.dto.request.DispensePresRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.PresPatientSearchRequestDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentPresDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres.*
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import vn.vietlife.pharmaservice.business.pharma.service.StockPresService
import vn.vietlife.utils.feign.dto.request.ExamPrescriptionFeignRequest
import vn.vietlife.utils.feign.dto.request.pharma.AddNewPharmaFromPresRequest
import vn.vietlife.utils.feign.dto.request.pharma.DeletePharmaFromPresRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/stock-pres")
class StockPresController(
    private val stockPresService: StockPresService,
) {

    @GetMapping
    fun search(search: SearchStockDocumentPresDTO, pageable: Pageable) =
        BaseResponse(stockPresService.search(search, pageable))

    @GetMapping("/pending-preses")
    fun searchPendingPreses(search: SearchStockDocumentPresDTO, pageable: Pageable) =
        BaseResponse(stockPresService.searchPending(search, pageable))

    @GetMapping("/dispensed-preses")
    fun searchDispensePreses(search: SearchStockDocumentPresDTO, pageable: Pageable) =
        BaseResponse(stockPresService.searchDispense(search, pageable))

    @GetMapping("/declined-preses")
    fun searchDeclined(search: SearchStockDocumentPresDTO, pageable: Pageable) =
        BaseResponse(stockPresService.searchDeclined(search, pageable))

    @GetMapping("/search-patients")
    fun searchByPatient(search: PresPatientSearchRequestDTO, pageable: Pageable) =
        BaseResponse(stockPresService.searchByPatient(search, pageable))

    @GetMapping("/find-pres-ids")
    fun findPresIds(@RequestParam patientId: UUID, @RequestParam type: PresType) =
        BaseResponse(stockPresService.searchByPatientId(patientId, type))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockPresService.getPresById(id))

    @GetMapping("/{id}/detail")
    fun getDetailById(@PathVariable id: UUID) = BaseResponse(stockPresService.getDetailById(id))

    @GetMapping("/{id}/detail-items")
    fun getDetailItemsById(@PathVariable id: UUID) = BaseResponse(stockPresService.getPresItemsByPsdId(id))

    @PostMapping
    fun create(model: StockDocumentPres) = BaseResponse(stockPresService.create(model))

    //Tao chung tu tạm
//    @PostMapping("/temp")
//    fun createTemp(@RequestBody model: StockDocumentRetailRequestDTO): BaseResponse {
//        return BaseResponse(stockPresService.createTempStockDocument(model))
//    }


    //Chỉ tạo chứng từ, không lưu chi tiết
    @PostMapping("/create-retail")
    fun createRetailPres(@RequestBody request: StockDocumentRetailRequestDTO) =
        BaseResponse(stockPresService.createRetailPres(request))

    @PutMapping("/{id}/update")
    fun updatePres(@RequestBody request: StockDocumentRetailRequestDTO, @PathVariable id: UUID) =
        BaseResponse(stockPresService.updateRetailPres(id, request))

    //Them thuoc vao chung tu
    @PostMapping("/add-medicine")
    fun addMedicine(@RequestBody @Validated detail: StockPresDetailItemRequest) =
        BaseResponse(stockPresService.addMedicine(detail))

    //Xoa thuoc khoi chung tu
    @PostMapping("/delete-medicine")
    fun deleteMedicine(@RequestBody detail: StockPresDetailItemRequest) =
        BaseResponse(stockPresService.deleteMedicine(detail))

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, model: StockDocumentPres) = BaseResponse(stockPresService.update(id, model))
//    @PostMapping("/dispense")
//    fun dispense(@RequestBody body: DispensePresRequestDTO): BaseResponse {
//        return BaseResponse(stockPresService.dispense(body))
//    }

    @PostMapping("/declined")
    fun declined(@RequestBody body: DispensePresRequestDTO) = BaseResponse(stockPresService.declined(body))

    @PostMapping("/un-declined")
    fun unDeclined(@RequestBody body: DispensePresRequestDTO) = BaseResponse(stockPresService.unDeclined(body))


    //Thanh toán
    @PostMapping("/pay")
    fun pay(@Valid @RequestBody request: PayPresRequest) = BaseResponse(stockPresService.payPresById(request))

    //Lấy data thanh toán
    @GetMapping("/pay")
    fun getPayInfo(@RequestParam psdIds: List<UUID>) = BaseResponse(stockPresService.getPayInfo(psdIds = psdIds))


    //Xuất thuốc
    @PostMapping("/dispense")
    fun dispense(@RequestBody body: DispensePresRequest) = BaseResponse(stockPresService.dispensePresByIds(body))

    @PostMapping("/create-stock-for-pres")
    fun createStockDocumentForPres(@RequestBody request: ExamPrescriptionFeignRequest) =
        BaseResponse(stockPresService.createStockDocumentForPres(request))


    @DeleteMapping("/delete-stock-for-pres/{presId}")
    fun deleteStockDocumentForPres(@PathVariable presId: UUID) =
        BaseResponse(stockPresService.deleteStockDocumentForPres(presId))


    @PostMapping("/add-pharma-to-pres")
    fun addNewPharmaToPres(@RequestBody request: AddNewPharmaFromPresRequest) =
        BaseResponse(stockPresService.addNewPharmaToPres(request))

    @DeleteMapping("/delete-pharma-from-pres")
    fun deletePharmaFromPres(@RequestBody request: DeletePharmaFromPresRequest) =
        BaseResponse(stockPresService.deletePharmaFromPres(request))

    @DeleteMapping("/declined-pending-preses")
    fun removePendingPres() = BaseResponse(stockPresService.declinedPendingPreses())


    @GetMapping("/{id}/summary-detail")
    fun getSummaryDetailByPsdId(@PathVariable id: UUID) = BaseResponse(stockPresService.getSummaryDetailByPsdId(id))


    @PatchMapping("/change-vat")
    fun changeVatDetail(@RequestBody request: ChangeVatDetail) = BaseResponse(stockPresService.changeVatDetail(request))

    @GetMapping("/{id}/discount")
    fun getDiscountPrice(
        request: PresDiscountPharmaRequest,
        @PathVariable id: UUID,
    ) = BaseResponse(stockPresService.getDiscountPrice(request, id))

    @GetMapping("/by-pres-code")
    fun getStockDocumentByPresCode(@RequestParam presCode: String) =
        BaseResponse(stockPresService.getStockDocumentByPresCode(presCode))

}