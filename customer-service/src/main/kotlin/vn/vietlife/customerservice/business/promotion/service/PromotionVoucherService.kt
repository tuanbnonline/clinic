package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionVoucherResponse
import vn.vietlife.customerservice.business.promotion.entity.PromotionVoucher
import vn.vietlife.customerservice.business.promotion.repository.PromotionVoucherRepository

@Service
@Transactional
class PromotionVoucherService(
    private val promotionVoucherRepository: PromotionVoucherRepository,
    private val modelMapper: ModelMapper
) {
    fun create(programId: Long, ids: List<Long>) {
        return ids.map {
            PromotionVoucher(
                programId = programId,
                voucherId = it
            )
        }.run {
            promotionVoucherRepository.saveAll(this)
        }
    }

    fun update(programId: Long, ids: List<Long>) {
        deleteByProgramId(programId)
        return ids.map {
            PromotionVoucher(
                programId = programId,
                voucherId = it
            )
        }.run {
            promotionVoucherRepository.saveAll(this)
        }
    }

    fun deleteByProgramId(programId: Long) {
        promotionVoucherRepository.deleteAllByProgramId(programId)
    }

    fun getByProgramId(programId: Long): MutableList<PromotionVoucherResponse> {
        return promotionVoucherRepository.findByProgramId(programId)
    }

}