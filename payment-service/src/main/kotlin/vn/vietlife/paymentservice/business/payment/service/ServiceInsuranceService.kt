package vn.vietlife.paymentservice.business.payment.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import vn.vietlife.paymentservice.business.payment.dto.request.InsuranceRequest
import vn.vietlife.paymentservice.business.payment.dto.request.ServiceInsuranceSearchModel
import vn.vietlife.paymentservice.business.payment.dto.response.ServiceInsuranceSearchDataModel
import vn.vietlife.paymentservice.business.payment.entity.InsurancePayment
import vn.vietlife.paymentservice.business.payment.entity.ServiceInsurance
import vn.vietlife.paymentservice.business.payment.entity.ServiceInsuranceDetail
import vn.vietlife.paymentservice.business.payment.repository.InsurancePaymentRepository
import vn.vietlife.paymentservice.business.payment.repository.ServiceInsuranceDetailRepository
import vn.vietlife.paymentservice.business.payment.repository.ServiceInsuranceRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.api.internal.OutpatientInternalApi
import java.math.BigDecimal
import java.util.*

@Service
class ServiceInsuranceService(
    val serviceInsuranceRepository: ServiceInsuranceRepository,
    val serviceInsuranceDetailRepository: ServiceInsuranceDetailRepository,
    val serviceInsuranceDetailService: ServiceInsuranceDetailService,
    val requestUtils: RequestUtils,
    private val outpatientClient: OutpatientInternalApi, // P2: port noi bo - cung transaction
    private val insurancePaymentRepository: InsurancePaymentRepository,
) {

    @Transactional
    fun create(request: InsuranceRequest): ServiceInsurance {

        try {
            if (request.serviceInsuranceId != null) {
                serviceInsuranceRepository.deleteById(request.serviceInsuranceId)
                serviceInsuranceDetailRepository.deleteAllByServiceInsuranceId(request.serviceInsuranceId)
            }
            val serviceInsurance = ServiceInsurance().apply {
                id = null
                patientId = request.patientId
                registerId = request.registerId
                insuranceId = request.insuranceId
                siteId = requestUtils.getSiteId()
                totalInsuranceAmount = request.lstServiceInsuranceDetailRequest
                    .sumOf { it.insuranceAmount ?: BigDecimal.ZERO }
            }
            serviceInsuranceRepository.save(serviceInsurance)

            val insurancePayment = InsurancePayment().apply{
                id = null
                siteId = requestUtils.getSiteId()
                insuranceId = request.insuranceId
                serviceInsuranceId = serviceInsurance.id
                totalInsuranceAmount = serviceInsurance.totalInsuranceAmount
                paidAmount = BigDecimal.ZERO
                leftOver = serviceInsurance.totalInsuranceAmount
                status = false
            }
            insurancePaymentRepository.save(insurancePayment)

            serviceInsurance.id?.let {
                serviceInsuranceDetailService.createLstInsuranceDetail(
                    request.lstServiceInsuranceDetailRequest,
                    it
                )
            }
            return serviceInsurance
        } catch (ex: Exception) {
            ex.printStackTrace()
            throw ex
        }
    }

    fun search(search: ServiceInsuranceSearchModel?, pageable: Pageable): Page<ServiceInsuranceSearchDataModel> {
//        if (StringUtils.isBlank(search?.customerCode)) {
//            search?.customerCode = null
//        }
//        if (StringUtils.isBlank(search?.registerCode)) {
//            search?.registerCode = null
//        }
//        if (StringUtils.isBlank(search?.customerName)) {
//            search?.customerName = null
//        }
//        if (StringUtils.isBlank(search?.revenueType)) {
//            search?.revenueType = null
//        }
        val siteId = requestUtils.getSiteId()
        return serviceInsuranceRepository.search(search, siteId, pageable)
    }

    fun getLstDetailsByInsuranceIdAndRegisterId(insuranceId: UUID?, registerId: UUID): List<ServiceInsuranceDetail> {
        return serviceInsuranceRepository.getLstDetailsByInsuranceIdAndRegisterId(insuranceId, registerId)
    }

    fun updateAddFeeId(serviceInsuranceId: UUID?, feeId: UUID?) {

        serviceInsuranceId?.let { id ->
            val serviceInsurance = serviceInsuranceRepository.findById(id).orElse(null)
            if (serviceInsurance != null) {
                serviceInsurance.feeId = feeId
                serviceInsuranceRepository.save(serviceInsurance)
            }
        }
    }

    fun updateStatus(insuranceId: UUID?): ServiceInsurance? {
        insuranceId?.let { id ->
            val serviceInsurance = serviceInsuranceRepository.findById(id).orElse(null)
            if (serviceInsurance != null) {
                serviceInsurance.status = !serviceInsurance.status!!
                serviceInsuranceRepository.save(serviceInsurance)

                //update patient-insurance
                outpatientClient.updatePatientInsurance(serviceInsurance.patientId, serviceInsurance.registerId)
            }
            return serviceInsurance
        }
        return null
    }

    fun getDetailById(serviceInsuranceId: UUID): ServiceInsurance? {
        return serviceInsuranceRepository.findByIdOrNull(serviceInsuranceId)
    }

}