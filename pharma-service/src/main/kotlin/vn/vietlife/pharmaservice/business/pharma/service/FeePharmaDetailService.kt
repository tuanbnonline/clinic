package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.pharmaservice.business.pharma.dto.response.FeePharmaDetailResponse
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharmaDetail
import vn.vietlife.pharmaservice.business.pharma.repository.FeePharmaDetailRepository
import java.util.*

@Service
@Transactional
class FeePharmaDetailService(
    private val feePharmaDetailRepository: FeePharmaDetailRepository,
) {

    fun saveAllDetail(feeId: UUID, details: List<FeePharmaDetail>): List<FeePharmaDetail> {
        feePharmaDetailRepository.deleteAllByFeeId(feeId)
        return details.map {
            it.feeId = feeId
            feePharmaDetailRepository.save(it)
        }
    }

    fun getAllByFeePharmaIdsIn(feePharmaIds: List<UUID>, pageable: Pageable): List<FeePharmaDetailResponse> {
        return feePharmaDetailRepository.findAllByStatusAndFeeIdsIn(feePharmaIds, pageable)
    }
}