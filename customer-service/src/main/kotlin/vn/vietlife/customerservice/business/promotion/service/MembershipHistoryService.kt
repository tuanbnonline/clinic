package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.response.MembershipHistoryTotalResponseDTO
import vn.vietlife.customerservice.business.promotion.repository.MembershipCardRepository
import java.math.BigDecimal
import java.util.UUID

@Service
@Transactional
class MembershipHistoryService(
    private val membershipCardRepository: MembershipCardRepository,
) {

    fun getTotalAmount(membershipCardId: UUID): MembershipHistoryTotalResponseDTO {
        val membershipHistoryTotalProjectionDTO = membershipCardRepository.getTotalAmount(membershipCardId)

        return MembershipHistoryTotalResponseDTO(
            totalCustomerPay = membershipHistoryTotalProjectionDTO.totalCustomerPay ?: BigDecimal.ZERO,
            totalCustomerDiscount = membershipHistoryTotalProjectionDTO.totalCustomerDiscount ?: BigDecimal.ZERO
        )
    }


}