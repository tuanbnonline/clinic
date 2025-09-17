package vn.vietlife.paymentservice.business.payment.service

import org.apache.commons.lang3.StringUtils
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.PaymentWaitingRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.PatientInforResponse
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentWaitingResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponse
import vn.vietlife.paymentservice.business.payment.repository.PaymentWaitingRepository
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class PaymentWaitingService(
    private val paymentWaitingRepo: PaymentWaitingRepository,
    private val requestUtils: RequestUtils
) {
    fun search(search: PaymentWaitingRequestDTO?, pageable: Pageable): Page<PaymentWaitingResponse> {
        if (StringUtils.isBlank(search?.customerCode)) {
            search?.customerCode = null;
        }
        if (StringUtils.isBlank(search?.registerCode)) {
            search?.registerCode = null;
        }
        if (StringUtils.isBlank(search?.customerName)) {
            search?.customerName = null;
        }
        if (StringUtils.isBlank(search?.revenueType)) {
            search?.revenueType = null;
        }
        val siteId = requestUtils.getSiteId()
        return paymentWaitingRepo.search(search, siteId, pageable)
    }

    fun findInforPatient(patientId: UUID, registerId: UUID?, serviceComboCustomerId: UUID?): PatientInforResponse {
        return paymentWaitingRepo.findInforPatient(patientId, registerId, serviceComboCustomerId)
    }

    fun getLstRegisterServiceByPatientId(patientId: UUID): List<RegisterServiceResponse> {
        return paymentWaitingRepo.getLstRegisterServiceByPatientId(patientId)
    }

}