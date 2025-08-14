package vn.vietlife.paymentservice.business.payment.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.PaymentWaitingRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.response.PatientInforResponse
import vn.vietlife.paymentservice.business.payment.dto.response.PaymentWaitingResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponse
import vn.vietlife.paymentservice.business.payment.repository.PaymentWaitingRepository
import java.util.*

@Service
class PaymentWaitingService(
    private val paymentWaitingRepo: PaymentWaitingRepository
) {
    fun search(search: PaymentWaitingRequestDTO?, pageable: Pageable): Page<PaymentWaitingResponse> {
        return paymentWaitingRepo.search(search, pageable)
    }

    fun findInforPatient(patientId: UUID, registerId: UUID): PatientInforResponse {
        return paymentWaitingRepo.findInforPatient(patientId, registerId)
    }

    fun getLstRegisterServiceByPatientId(patientId: UUID): List<RegisterServiceResponse> {
        return paymentWaitingRepo.getLstRegisterServiceByPatientId(patientId)
    }

}