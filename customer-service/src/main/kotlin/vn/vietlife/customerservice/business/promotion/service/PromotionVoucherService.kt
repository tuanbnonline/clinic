package vn.vietlife.customerservice.business.promotion.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionVoucherResponse
import vn.vietlife.customerservice.business.promotion.entity.PromotionVoucher
import vn.vietlife.customerservice.business.promotion.repository.PromotionVoucherRepository
import java.util.*

@Service
@Transactional
class PromotionVoucherService(
    private val promotionVoucherRepository: PromotionVoucherRepository,
    private val modelMapper: ModelMapper
) {
    fun create(programId: UUID, ids: List<UUID>) {
        return ids.map {
            PromotionVoucher(
                programId = programId,
                voucherId = it
            )
        }.run {
            promotionVoucherRepository.saveAll(this)
        }
    }

    fun update(programId: UUID, ids: List<UUID>) {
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

    fun deleteByProgramId(programId: UUID) {
        promotionVoucherRepository.deleteAllByProgramId(programId)
    }

    fun getByProgramId(programId: UUID): MutableList<PromotionVoucherResponse> {
        return promotionVoucherRepository.findByProgramId(programId)
    }

    fun getByVoucherSerial(serial: String): PromotionVoucher {
        return promotionVoucherRepository.findByVoucherSerial(serial)
    }

}