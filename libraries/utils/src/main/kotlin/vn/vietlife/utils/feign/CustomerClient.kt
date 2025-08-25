package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.utils.feign.dto.request.ComboServiceCustomerUpdateUsageCountFeign
import vn.vietlife.utils.feign.dto.response.PricePolicyFeignResponse
import vn.vietlife.utils.feign.dto.response.PromotionProgramFeignResponse
import vn.vietlife.utils.feign.dto.response.feign.MembershipHistoryFeign
import vn.vietlife.utils.feign.dto.response.feign.VoucherSerialFeignResponse
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@FeignClient(name = "customer-service")
interface CustomerClient {

    @PutMapping("/api/v1/voucher-serials/update")
    fun updateVoucherSerial(@RequestBody requestDTO: VoucherSerialFeignResponse): ResponseEntity<Void>

    @PutMapping("/api/v1/service-customer-combos/payment-status")
    fun updateServiceComboCustomer(
        @RequestParam serviceComboCustomerId: UUID?
    ): ResponseEntity<Void>

    @PostMapping("/api/v1/appointments/{id}/assign-register-and-complete")
    fun assignRegisterToAppointmentAndComplete(
        @PathVariable id: UUID, @RequestParam registerId: UUID
    ): ResponseEntity<Unit>

    @PutMapping("/api/v1/service-customer-combo-details/update-usage-count-service")
    fun updateUsageCount(
        @RequestBody lstRequestDTO: List<ComboServiceCustomerUpdateUsageCountFeign>,
        @RequestParam serviceComboCustomerId: UUID?
    ): ResponseEntity<Void>

    @PutMapping("/api/v1/membership-history")
    fun insertMemberShipHistory(@RequestBody request: MembershipHistoryFeign): ResponseEntity<Void>


    @GetMapping("/api/v1/price-policies/{id}")
    fun getPricePolicyById(@PathVariable id: UUID): ResponseEntity<PricePolicyFeignResponse>

    @GetMapping("/api/v1/vouchers/{id}")
    fun getVoucherById(@PathVariable id: UUID): ResponseEntity<BaseResponse>

    @GetMapping("/api/v1/membership-cards/{id}")
    fun getMembershipById(@PathVariable id: UUID): ResponseEntity<BaseResponse>

    @GetMapping("/api/v1/promotion-programs/{id}")
    fun getPromotionProgramById(@PathVariable id: UUID): ResponseEntity<PromotionProgramFeignResponse>


    @GetMapping("/api/v1/service-customer-combos/{id}")
    fun getComboById(@PathVariable id: UUID): ResponseEntity<BaseResponse>

    @PutMapping("/api/v1/voucher-serials/get-and-update")
    fun getAndUpdateVoucherSerial(@RequestParam serial: String?, @RequestParam patientId: UUID?, @RequestParam registerId: UUID? ): ResponseEntity<BaseResponse>

    @GetMapping("/api/v1/membership-card-serials/check-not-exists")
    fun getMembershipSerial(@RequestParam serial: String?): ResponseEntity<BaseResponse>


}