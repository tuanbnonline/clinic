package vn.vietlife.paymentservice.business.payment.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.InsurancePaymentRequest
import vn.vietlife.paymentservice.business.payment.dto.request.InsurancePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.InsurancePaymentSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.InsurancePayment
import vn.vietlife.paymentservice.business.payment.repository.InsurancePaymentRepository
import vn.vietlife.utils.RequestUtils
import java.math.BigDecimal

@Service
class InsurancePaymentService(
    val requestUtils: RequestUtils,
    val insurancePaymentRepository: InsurancePaymentRepository,
) {

    fun search(search: InsurancePaymentSearchModel?, pageable: Pageable): Page<InsurancePaymentSearchDataModel> {
        val siteId = requestUtils.getSiteId()
        return insurancePaymentRepository.search(search, siteId, pageable)
    }

    fun update(request: InsurancePaymentRequest): InsurancePayment {
        val entity = insurancePaymentRepository.findById(request.insurancePaymentId!!)
            .orElseThrow { RuntimeException("InsurancePayment not found") }

        val diff = request.paidAmount?.let { request.amountNeedToPay?.minus(it) }

        entity.apply {
            paymentDate = request.paymentDate
            paymentMethod = request.paymentMethod
            paidAmount = request.paidAmount
            note = request.note
            if (diff != null) {
                leftOver = if (diff.compareTo(BigDecimal.ZERO) == 0)
                    BigDecimal.ZERO
                else
                    diff
            }
            status = true
        }

        return insurancePaymentRepository.save(entity)
    }
}