package vn.vietlife.customerservice.business.promotion.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionMembershipResponse
import vn.vietlife.customerservice.business.promotion.entity.PromotionMembership
import vn.vietlife.customerservice.business.promotion.repository.PromotionMembershipCardRepository

@Service
class PromotionMembershipCardService(
    private val promotionMembershipCardRepository: PromotionMembershipCardRepository,
    private val modelMapper: ModelMapper
) {
    fun create(programId: Long, codes: List<String>) {
        return codes.map {
            PromotionMembership(
                programId = programId,
                membershipCardCode = it
            )
        }.run {
            promotionMembershipCardRepository.saveAll(this)
        }
    }

    fun update(programId: Long, codes: List<String>) {
        deleteByProgramId(programId)
        return codes.map {
            PromotionMembership(
                programId = programId,
                membershipCardCode = it
            )
        }.run {
            promotionMembershipCardRepository.saveAll(this)
        }
    }

    fun deleteByProgramId(programId: Long) {
        promotionMembershipCardRepository.deleteAllByProgramId(programId)
    }

    fun getByProgramId(programId: Long): MutableList<PromotionMembershipResponse> {
        return promotionMembershipCardRepository.findByProgramId(programId)
    }
}