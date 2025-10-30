package vn.vietlife.paymentservice.business.payment.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.InsuranceRequest
import vn.vietlife.paymentservice.business.payment.entity.ServiceInsurance
import vn.vietlife.paymentservice.business.payment.repository.ServiceInsuranceRepository
import java.math.BigDecimal

@Service
class ServiceInsuranceService(
    val serviceInsuranceRepository: ServiceInsuranceRepository,
    val serviceInsuranceDetailService: ServiceInsuranceDetailService
) {

    @Transactional
    fun create(request: InsuranceRequest): ServiceInsurance {

        try {
            val serviceInsurance = ServiceInsurance().apply {
                id = null
                patientId = request.patientId
                registerId = request.registerId
                totalInsuranceAmount = request.lstServiceInsuranceDetailRequest
                    .sumOf { it.insuranceAmount ?: BigDecimal.ZERO }
            }
            serviceInsuranceRepository.save(serviceInsurance)
            serviceInsurance.id?.let {
                serviceInsuranceDetailService.createLstInsuranceDetail(request.lstServiceInsuranceDetailRequest,
                    it
                )
            }
            return serviceInsurance
        } catch (ex: Exception) {
            ex.printStackTrace()
            throw ex
        }
    }
}