package vn.vietlife.paymentservice.business.payment.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.InsurancePaymentSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.InsurancePaymentSearchDataModel
import vn.vietlife.paymentservice.business.payment.repository.InsurancePaymentRepository
import vn.vietlife.utils.RequestUtils

@Service
class InsurancePaymentService(
    val requestUtils: RequestUtils,
    val insurancePaymentRepository: InsurancePaymentRepository,
) {

    fun search(search: InsurancePaymentSearchModel?, pageable: Pageable): Page<InsurancePaymentSearchDataModel> {
        val siteId = requestUtils.getSiteId()
        return insurancePaymentRepository.search(search, siteId, pageable)
    }
}