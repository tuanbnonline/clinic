package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import vn.vietlife.utils.feign.dto.request.ComboServiceCustomerUpdateUsageCountFeign
import vn.vietlife.utils.feign.dto.response.ServiceComboFeignResponse
import vn.vietlife.utils.feign.dto.response.customer.*
import vn.vietlife.utils.feign.dto.response.feign.MembershipHistoryFeign
import vn.vietlife.utils.payload.FeignResponse
import vn.vietlife.utils.payload.FeignResponsePage
import java.util.*

// P3: customer-service hợp nhất vào his-core
@FeignClient(name = "his-core", contextId = "customerClient")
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


    //    @PutMapping("/api/v1/voucher-serials/get-and-update")
//    fun getAndUpdateVoucherSerial(
//        @RequestParam serial: String?,
//        @RequestParam patientId: UUID?,
//        @RequestParam registerId: UUID?,
//    ): FeignResponse<UUID?>
    @GetMapping("/api/v1/voucher-serials/by-serial")
    fun getVoucherSerialBySerial(@RequestParam serial: String?): FeignResponse<VoucherSerialEntityFeignResponse?>
//    @GetMapping("/api/v1/voucher-serials/by-serial")
//    fun getVoucherSerialBySerial(@RequestParam serial: String?): FeignResponse<UUID?>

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

    @GetMapping("/api/v1/voucher-serials/{id}")
    fun getVoucherSerialById(@PathVariable id: UUID): FeignResponse<VoucherSerialFeignResponse>

    @GetMapping("/api/v1/membership-card-serials/{id}")
    fun getMembershipSerialById(@PathVariable id: UUID): FeignResponse<MembershipCardSerialFeignResponse>

    @GetMapping("/api/v1/survey-responses/exists-by-survey-id")
    fun existsBySurveyIdAndIsDeletedFalse(@RequestParam surveyId: UUID): FeignResponse<Boolean>

    @PostMapping("/api/v1/survey-responses/examination")
    fun saveExamSurveyResponse(
        @RequestParam surveyResponseId: UUID?,
        @RequestParam hasSurvey: Boolean,
        @RequestBody data: Map<String, Any?>,
    ): FeignResponse<Map<String, Any?>>

    @PostMapping("/api/v1/survey-responses/{surveyResponseId}/answers")
    fun saveSurveyResponseAnswers(
        @PathVariable surveyResponseId: UUID?,
        @RequestBody data: List<Map<String, Any?>>,
    ): FeignResponse<List<Map<String, Any?>>>

    @PostMapping("/api/v1/survey-responses")
    fun saveSurveyResponseAnswers(
        @RequestBody data: Map<String, Any?>,
    ): FeignResponse<Map<String, Any?>>

    @GetMapping("/api/v1/survey-responses/register-exam-patient")
    fun getSurveyByRegisterExamPatient(
        @RequestParam registerId: UUID,
        @RequestParam examId: UUID,
        @RequestParam patientId: UUID,
    ): FeignResponse<Map<String, Any?>>

    @GetMapping("/api/v1/voucher-serials/by-serial")
    fun getVoucherSerialByPromotionIdAndSerial(
        @RequestParam voucherId: UUID?,
        @RequestParam serial: String?
    ): FeignResponse<String?>

    @GetMapping("/api/v1/voucher-serials/by-serial")
    fun getMembershipSerialByPromotionIdAndSerial(
        @RequestParam promotionProgramId: UUID?,
        @RequestParam serial: String?
    ): FeignResponse<UUID?>

    @GetMapping("/api/v1/promotion-voucher/by-serial")
    fun getPromotionVoucherBySerial(@RequestParam serial: String?): FeignResponse<PromotionVoucherEntityFeign?>

    @GetMapping("/api/v1/promotion-membership/by-serial")
    fun getPromotionMembershipBySerial(@RequestParam serial: String?): FeignResponse<PromotionMembershipEntityFeign?>

    @GetMapping("/api/v1/promotion-pharmas")
    fun getPromotionPharmas(
        @RequestParam programId: UUID,
        pageable: Pageable,
    ): FeignResponsePage<PromotionPharmaFeignResponse?>


    @GetMapping("/api/v1/promotion-discount-tier/pharma/discount")
    fun getDiscountByPharmaGroupIdAndPromotionIdAndIndex(
        @RequestParam pharmaGroupId: UUID,
        @RequestParam promotionId: UUID,
        @RequestParam index: Int,
    ): FeignResponse<Double?>
}