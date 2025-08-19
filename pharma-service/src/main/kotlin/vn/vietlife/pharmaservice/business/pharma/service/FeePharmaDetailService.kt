package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.entity.FeePharmaDetail
import vn.vietlife.pharmaservice.business.pharma.repository.FeePharmaDetailRepository
import java.util.*

@Service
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
}