package vn.vietlife.paymentservice.business.payment.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.PaymentWaitingRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.PatientInforResponse
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentWaitingResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponse
import vn.vietlife.paymentservice.business.payment.repository.PaymentWaitingRepository
import org.apache.commons.lang3.StringUtils;

@Service
class PaymentWaitingService(
    private val paymentWaitingRepo: PaymentWaitingRepository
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

        return paymentWaitingRepo.search(search, pageable)
    }

    fun findInforPatient(patientId: Long, registerId: Long): PatientInforResponse {
        return paymentWaitingRepo.findInforPatient(patientId, registerId)
    }

    fun getLstRegisterServiceByPatientId(patientId: Long): List<RegisterServiceResponse> {
        return paymentWaitingRepo.getLstRegisterServiceByPatientId(patientId)
    }

}