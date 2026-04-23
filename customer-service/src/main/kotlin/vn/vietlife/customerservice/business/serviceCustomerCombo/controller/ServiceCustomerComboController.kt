package vn.vietlife.customerservice.business.serviceCustomerCombo.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.SearchServiceCustomerComboRequestDTO
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.ServiceCustomerComboRequestDTO
import vn.vietlife.customerservice.business.serviceCustomerCombo.service.ServiceCustomerComboService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/service-customer-combos")
class ServiceCustomerComboController(
    private val serviceCustomerComboService: ServiceCustomerComboService
) {

    @GetMapping
    fun search(search: SearchServiceCustomerComboRequestDTO, pageable: Pageable) =
        BaseResponse(serviceCustomerComboService.search(search, pageable))

    @GetMapping("details")
    fun searchDetails(search: SearchServiceCustomerComboRequestDTO, pageable: Pageable) =
        BaseResponse(serviceCustomerComboService.searchDetails(search, pageable))

    @GetMapping("/details/with-members")
    fun searchWithMember(search: SearchServiceCustomerComboRequestDTO, pageable: Pageable) =
        BaseResponse(serviceCustomerComboService.searchDetailsWithMember(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(serviceCustomerComboService.getById(id))

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(serviceCustomerComboService.getByIdDetail(id))

    @PostMapping
    fun create(@RequestBody request: ServiceCustomerComboRequestDTO) =
        BaseResponse(serviceCustomerComboService.createServiceCustomerCombo(request))

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody request: ServiceCustomerComboRequestDTO) =
        BaseResponse(serviceCustomerComboService.updateServiceCustomerCombo(id, request))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID) = BaseResponse(serviceCustomerComboService.deleteById(id))

    @PutMapping("/payment-status")
    fun updatePaymentStatus(@RequestParam serviceComboCustomerId: UUID) =
        BaseResponse(serviceCustomerComboService.updatePaymentStatus(serviceComboCustomerId))

    @GetMapping("/{patientId}/search")
    fun getByPatientId(@PathVariable patientId: UUID) =
        BaseResponse(serviceCustomerComboService.getByPatientId(patientId))

    @Deprecated("Không sử dụng nữa")
    @GetMapping("get-all-service-combo-by-ids")
    fun getAllServiceComboByServiceCustomerComboIds(@RequestParam ids: List<UUID>) =
        BaseResponse(serviceCustomerComboService.getAllServiceComboByServiceCustomerComboIds(ids))

    @GetMapping("{serviceComboCustomerId}/total-amount")
    fun getTotalAmountByServiceComboCustomerId(@PathVariable serviceComboCustomerId: UUID) =
        BaseResponse(serviceCustomerComboService.getTotalAmountByServiceComboCustomerId(serviceComboCustomerId))

    @GetMapping("member/{id}")
    fun getServiceComboCustomerForMember(@PathVariable id: UUID) =
        BaseResponse(serviceCustomerComboService.getServiceComboCustomerForMember(id))

    @GetMapping("export")
    fun export(searchModel: SearchServiceCustomerComboRequestDTO, response: HttpServletResponse) =
        serviceCustomerComboService.exportJdbcStreaming(searchModel, response)
}