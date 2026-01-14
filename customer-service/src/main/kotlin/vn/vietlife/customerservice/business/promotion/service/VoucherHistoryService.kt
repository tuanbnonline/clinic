package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherHistoryTotalResponseDTO
import vn.vietlife.customerservice.business.promotion.repository.VoucherRepository
import java.math.BigDecimal
import java.util.UUID

@Service
@Transactional
class VoucherHistoryService(
    private val voucherRepository: VoucherRepository,
) {

    fun getTotalAmount(voucherId: UUID): VoucherHistoryTotalResponseDTO {
        val membershipHistoryTotalProjectionDTO = voucherRepository.getTotalAmount(voucherId)

        return VoucherHistoryTotalResponseDTO(
            totalPay = membershipHistoryTotalProjectionDTO.totalPay ?: BigDecimal.ZERO,
            totalDiscount = membershipHistoryTotalProjectionDTO.totalDiscount ?: BigDecimal.ZERO
        )
    }
}