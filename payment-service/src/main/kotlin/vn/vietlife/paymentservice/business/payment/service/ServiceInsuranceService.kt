package vn.vietlife.paymentservice.business.payment.service

import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.InsuranceRequest
import vn.vietlife.paymentservice.business.payment.entity.ServiceInsuranceEntity
import vn.vietlife.paymentservice.business.payment.repository.ServiceInsuranceRepository

@Service
class ServiceInsuranceService(
    val serviceInsuranceRepository: ServiceInsuranceRepository
) {

    fun saveLstInsurance(lstInsuranceRequest: List<InsuranceRequest>) {
        if (lstInsuranceRequest.isEmpty()) {
            return
        }
        try {
            val insurances = lstInsuranceRequest.map { dto ->
                ServiceInsuranceEntity().apply {
                    id = null
                    patientId = dto.patientId
                    registerId = dto.registerId
                    registerCode = dto.registerCode
                    registerServiceId = dto.registerServiceId
                    serviceId = dto.serviceId
                    insuranceRate = dto.insuranceRate
                    insuranceAmount = dto.insuranceAmount
                }
            }
            serviceInsuranceRepository.saveAll(insurances)
        } catch (ex: Exception) {
            ex.printStackTrace()
            throw ex
        }
    }
}