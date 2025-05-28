package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionPolicyRequestDTO
import vn.vietlife.customerservice.business.promotion.dto.response.ProgramPoliciesResponse

@Service
@Transactional
class PromotionPolicyService(
    private val promotionRegisterTypeService: PromotionRegisterTypeService,
    private val promotionMembershipCardService: PromotionMembershipCardService,
    private val promotionVoucherService: PromotionVoucherService,
) {
    fun create(request: PromotionPolicyRequestDTO): Boolean {
        promotionRegisterTypeService.create(request.programId!!, request.pricePolicyIds)
        promotionMembershipCardService.create(request.programId!!, request.memcardCodes)
        promotionVoucherService.create(request.programId!!, request.voucherCodes)
        return true
    }

    fun update(request: PromotionPolicyRequestDTO): Boolean {
        promotionRegisterTypeService.update(request.programId!!, request.pricePolicyIds)
        promotionMembershipCardService.update(request.programId!!, request.memcardCodes)
        promotionVoucherService.update(request.programId!!, request.voucherCodes)
        return true
    }

    fun getByProgramId(programId: Long): ProgramPoliciesResponse {
        return ProgramPoliciesResponse(
            vouchers = promotionVoucherService.getByProgramId(programId),
            cards = promotionMembershipCardService.getByProgramId(programId),
            registerTypes = promotionRegisterTypeService.getByProgramId(programId)
        )
    }

}