package vn.vietlife.paymentservice.business.payment.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.PaymentWaitingRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.PatientInforResponse
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentWaitingResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponseDTO
import vn.vietlife.paymentservice.business.payment.repository.PaymentWaitingRepository

@Service
class PaymentWaitingService(
    private val paymentWaitingRepo: PaymentWaitingRepository
) {
    fun search(search: PaymentWaitingRequestDTO?, pageable: Pageable): Page<PaymentWaitingResponse> {
        return paymentWaitingRepo.search(search, pageable)
    }

    fun findInforPatientByPatientId(patientId: Long): PatientInforResponse {
        return paymentWaitingRepo.findInforPatientByPatientId(patientId)
    }

    fun getLstRegisterServiceByPatientId(patientId: Long): List<RegisterServiceResponseDTO> {
        return paymentWaitingRepo.getLstRegisterServiceByPatientId(patientId)
    }

}