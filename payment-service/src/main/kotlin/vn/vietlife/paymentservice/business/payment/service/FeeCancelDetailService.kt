package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeCancelDetail
import vn.vietlife.paymentservice.business.payment.repository.FeeCancelDetailRepository
import java.util.*

@Service
class FeeCancelDetailService(
    private val feeCancelDetailRepository: FeeCancelDetailRepository
) {

    fun getLstFeeCancelDetail(patientId: UUID, registerId: UUID?, serviceComboCustomerId: UUID?): List<HmsFeeCancelDetail> {
        return feeCancelDetailRepository.getLstFeeCancelDetail(patientId, registerId, serviceComboCustomerId)
    }
}