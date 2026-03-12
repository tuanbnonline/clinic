package vn.vietlife.paymentservice.business.payment.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.ServiceInsuranceDetailRequest
import vn.vietlife.paymentservice.business.payment.entity.ServiceInsuranceDetail
import vn.vietlife.paymentservice.business.payment.repository.ServiceInsuranceDetailRepository
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class ServiceInsuranceDetailService(
    private val serviceInsuranceDetailRepository: ServiceInsuranceDetailRepository,
    private val requestUtils: RequestUtils
) {

    @Transactional
    fun createLstInsuranceDetail(lstInsuranceDetail: List<ServiceInsuranceDetailRequest>, serviceInsuranceId: UUID): Unit {
        try {
            val insuranceDetails = lstInsuranceDetail.map { dto ->
                ServiceInsuranceDetail().apply {
                    id = null
                    this.serviceInsuranceId = serviceInsuranceId
                    registerId = dto.registerId
                    registerServiceId = dto.registerServiceId
                    serviceId = dto.serviceId
                    insuranceRate = dto.insuranceRate
                    insuranceAmount = dto.insuranceAmount
                    siteId = requestUtils.getSiteId()
                }
            }
            serviceInsuranceDetailRepository.saveAll(insuranceDetails)
        } catch (ex: Exception) {
            ex.printStackTrace()
            throw ex
        }
    }
}