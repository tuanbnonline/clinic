package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.utils.feign.config.FeignConfig
import vn.vietlife.utils.feign.dto.request.ComboServiceCustomerUpdateUsageCountFeign
import vn.vietlife.utils.feign.dto.response.ServiceComboFeignResponse
import vn.vietlife.utils.feign.dto.response.customer.MembershipCardSerialFeignResponse
import vn.vietlife.utils.feign.dto.response.customer.PricePolicyFeignResponse
import vn.vietlife.utils.feign.dto.response.customer.PromotionFeignResponse
import vn.vietlife.utils.feign.dto.response.customer.ServiceCustomerComboFeignResponse
import vn.vietlife.utils.feign.dto.response.feign.MembershipHistoryFeign
import vn.vietlife.utils.feign.dto.response.feign.VoucherSerialFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import vn.vietlife.utils.payload.FeignResponsePage
import java.util.*

@FeignClient(name = "customer-service", configuration = [FeignConfig::class])
interface CustomerClient {

    @PutMapping("/api/v1/voucher-serials/update")
    fun updateVoucherSerial(@RequestBody requestDTO: VoucherSerialFeignResponse): ResponseEntity<Void>

    @PutMapping("/api/v1/service-customer-combos/payment-status")
    fun updateServiceComboCustomer(
        @RequestParam serviceComboCustomerId: UUID?,
    ): ResponseEntity<Void>

    @PostMapping("/api/v1/appointments/{id}/assign-register-and-complete")
    fun assignRegisterToAppointmentAndComplete(
        @PathVariable id: UUID, @RequestParam registerId: UUID,
    ): ResponseEntity<Unit>

    @PutMapping("/api/v1/service-customer-combo-details/update-usage-count-service")
    fun updateUsageCount(
        @RequestBody lstRequestDTO: List<ComboServiceCustomerUpdateUsageCountFeign>,
        @RequestParam serviceComboCustomerId: UUID?,
    ): ResponseEntity<Void>

    @PutMapping("/api/v1/membership-history")
    fun insertMemberShipHistory(@RequestBody request: MembershipHistoryFeign): ResponseEntity<Void>

    @GetMapping("/api/v1/service-customer-combos/get-all-service-combo-by-ids")
    fun getAllServiceComboByServiceCustomerComboIds(@RequestParam ids: List<UUID>): FeignResponse<ServiceComboFeignResponse>


    @PutMapping("/api/v1/voucher-serials/get-and-update")
    fun getAndUpdateVoucherSerial(
        @RequestParam serial: String?,
        @RequestParam patientId: UUID?,
        @RequestParam registerId: UUID?
    ): FeignResponse<UUID?>

    @GetMapping("/api/v1/membership-card-serials/check-not-exists")
    fun getMembershipSerial(@RequestParam serial: String?): FeignResponse<UUID?>


    @GetMapping("/api/v1/price-policies")
    fun searchPricePolicy(
        @RequestParam pricePolicyId: UUID?,
        pageable: Pageable,
    ): FeignResponsePage<PricePolicyFeignResponse>

    @GetMapping("/api/v1/membership-card-serials")
    fun searchMembershipSerial(
        @RequestParam membershipSerialId: UUID?,
        pageable: Pageable,
    ): FeignResponsePage<MembershipCardSerialFeignResponse>

    @GetMapping("/api/v1/voucher-serials")
    fun searchVoucherSerial(
        @RequestParam voucherSerialId: UUID?,
        pageable: Pageable,
    ): FeignResponsePage<VoucherSerialFeignResponse>

    @GetMapping("/api/v1/promotion-programs")
    fun searchPromotionPrograms(
        @RequestParam programId: UUID?,
        pageable: Pageable,
    ): FeignResponsePage<PromotionFeignResponse>

    @GetMapping("/api/v1/service-customer-combos")
    fun searchServiceCustomerCombo(
        @RequestParam serviceCustomerComboId: UUID?,
        pageable: Pageable,
    ): FeignResponsePage<ServiceCustomerComboFeignResponse>


}