package vn.vietlife.customerservice.business.promotion.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionMembershipResponse
import vn.vietlife.customerservice.business.promotion.entity.PromotionMembership
import vn.vietlife.customerservice.business.promotion.repository.PromotionMembershipCardRepository
import java.util.*

@Service
class PromotionMembershipCardService(
    private val promotionMembershipCardRepository: PromotionMembershipCardRepository,
    private val modelMapper: ModelMapper
) {
    fun create(programId: UUID, ids: List<UUID>) {
        return ids.map {
            PromotionMembership(
                programId = programId,
                membershipCardId = it
            )
        }.run {
            promotionMembershipCardRepository.saveAll(this)
        }
    }

    fun update(programId: UUID, ids: List<UUID>) {
        deleteByProgramId(programId)
        return ids.map {
            PromotionMembership(
                programId = programId,
                membershipCardId = it
            )
        }.run {
            promotionMembershipCardRepository.saveAll(this)
        }
    }

    fun deleteByProgramId(programId: UUID) {
        promotionMembershipCardRepository.deleteAllByProgramId(programId)
    }

    fun getByProgramId(programId: UUID): MutableList<PromotionMembershipResponse> {
        return promotionMembershipCardRepository.findByProgramId(programId)
    }

    fun getByMembershipSerial(serial: String): PromotionMembership {
        return promotionMembershipCardRepository.findByMembershipSerial(serial)
    }
}