package vn.vietlife.customerservice.business.promotion.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherHistoryRequest
import vn.vietlife.customerservice.business.promotion.entity.VoucherHistory
import vn.vietlife.customerservice.business.promotion.repository.VoucherHistoryRepository
import java.time.LocalDate

@Service
class VoucherHistoryService(
    private val voucherHistoryRepository: VoucherHistoryRepository,
    private val modelMapper: ModelMapper,
) {

    fun create(request: VoucherHistoryRequest): VoucherHistory? {
        val entity = modelMapper.map(request, VoucherHistory::class.java).apply {
            date = LocalDate.now()
            serial = request.discountRefNo
        }

        return voucherHistoryRepository.save(entity)
    }
}