package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionPolicyRequestDTO
import vn.vietlife.customerservice.business.promotion.dto.response.ProgramPoliciesResponse
import java.util.*

@Service
@Transactional
class PromotionPolicyService(
    private val promotionRegisterTypeService: PromotionRegisterTypeService,
    private val promotionMembershipCardService: PromotionMembershipCardService,
    private val promotionVoucherService: PromotionVoucherService,
) {
    fun create(request: PromotionPolicyRequestDTO): Boolean {
        promotionRegisterTypeService.create(request.programId!!, request.pricePolicyIds)
        promotionMembershipCardService.create(request.programId!!, request.memcardIds)
        promotionVoucherService.create(request.programId!!, request.voucherIds)
        return true
    }

    fun update(request: PromotionPolicyRequestDTO): Boolean {
        promotionRegisterTypeService.update(request.programId!!, request.pricePolicyIds)
        promotionMembershipCardService.update(request.programId!!, request.memcardIds)
        promotionVoucherService.update(request.programId!!, request.voucherIds)
        return true
    }

    fun getByProgramId(programId: UUID): ProgramPoliciesResponse {
        return ProgramPoliciesResponse(
            vouchers = promotionVoucherService.getByProgramId(programId),
            cards = promotionMembershipCardService.getByProgramId(programId),
            registerTypes = promotionRegisterTypeService.getByProgramId(programId)
        )
    }

}