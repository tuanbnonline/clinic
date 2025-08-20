package vn.vietlife.customerservice.business.promotion.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipHistoryRequestRequest
import vn.vietlife.customerservice.business.promotion.entity.MembershipHistory
import vn.vietlife.customerservice.business.promotion.repository.MembershipHistoryRepository
import java.time.LocalDate

@Service
class MembershipHistoryService(
    private val repo: MembershipHistoryRepository,
    private val modelMapper: ModelMapper,
) {

    fun create(request: MembershipHistoryRequestRequest): MembershipHistory? {
        val entity = modelMapper.map(request, MembershipHistory::class.java).apply {
            date = LocalDate.now()
        }

        return repo.save(entity)
    }
}