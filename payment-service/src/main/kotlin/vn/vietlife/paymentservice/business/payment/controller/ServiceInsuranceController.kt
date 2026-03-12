package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.InsuranceRequest
import vn.vietlife.paymentservice.business.payment.dto.request.PaymentWaitingRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.ServiceInsuranceSearchModel
import vn.vietlife.paymentservice.business.payment.service.ServiceInsuranceService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*


@RestController
@RequestMapping("/api/v1/service-insurance")
class ServiceInsuranceController(
    val serviceInsuranceService: ServiceInsuranceService
) {

    @PostMapping("")
    fun save(@RequestBody request: InsuranceRequest) =
        BaseResponse(serviceInsuranceService.create(request))

    @GetMapping("")
    fun search(
        search: ServiceInsuranceSearchModel?, pageable: Pageable
    ) = BaseResponse(serviceInsuranceService.search(search, pageable))

    @GetMapping("details-by-insurance-and-register")
    fun getLstDetailsByInsuranceIdAndRegisterId(
        @RequestParam insuranceId: UUID?, @RequestParam registerId: UUID
    ) = BaseResponse(serviceInsuranceService.getLstDetailsByInsuranceIdAndRegisterId(insuranceId, registerId))

    @PutMapping("payment-confirm/{id}")
    fun paymentConfirmServiceInsurance(@PathVariable id: UUID) =
        BaseResponse(serviceInsuranceService.updateStatus(id))

    @GetMapping("details/{serviceInsuranceId}")
    fun getById(
        @PathVariable serviceInsuranceId: UUID) = BaseResponse(serviceInsuranceService.getDetailById(serviceInsuranceId))
}