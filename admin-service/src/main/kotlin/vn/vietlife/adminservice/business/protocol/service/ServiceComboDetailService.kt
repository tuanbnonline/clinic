package vn.vietlife.adminservice.business.protocol.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServiceAdditionalFeeResponse
import vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServiceDTO
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import vn.vietlife.adminservice.business.protocol.repository.ServiceComboDetailRepository
import vn.vietlife.adminservice.business.protocol.repository.ServiceComboRepository
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.response.PatientWaitingServiceFeignResponse
import java.util.*

@Service
class ServiceComboDetailService(
    private val serviceComboRepository: ServiceComboRepository,
    private val serviceComboDetailRepository: ServiceComboDetailRepository,
    private val outpatientClient: OutpatientClient,
    objectMapper: ObjectMapper,
) : ACategoryService<ServiceComboDetail>(serviceComboDetailRepository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_COMBO_DETAIL

    fun getByCombo(comboId: UUID) = serviceComboDetailRepository.findByCombo(comboId)

    fun getById(id: UUID) = serviceComboDetailRepository.findById(id)

    @Transactional
    fun saveDetails(comboId: UUID, serviceComboDetails: List<ServiceComboDetail>) {
        val currentServiceComboDetails =
            serviceComboDetailRepository.findByComboIdAndIsActiveTrueAndIsDeletedFalse(comboId)
        currentServiceComboDetails.forEach {
            it.isDeleted = true
        }
        serviceComboDetailRepository.saveAll(currentServiceComboDetails)

        serviceComboDetails.forEach { serviceComboDetail -> serviceComboDetail.comboId = comboId }

        val serviceCombo = serviceComboRepository.findById(comboId).orElse(null)
        if (serviceCombo != null) {
            serviceCombo.price = serviceComboDetails.sumOf { it.priceCombo ?: 0.0 }
            serviceCombo.priceSell = serviceComboDetails.sumOf { (it.priceBasic ?: 0.0) * (it.quantity ?: 0) }
            serviceComboRepository.save(serviceCombo)
        }

        serviceComboDetailRepository.saveAll(serviceComboDetails)
    }

    fun getPrescribedService(comboId: UUID): List<PrescribedServiceDTO> {
        val prescribedServices = serviceComboDetailRepository.findPrescribedServiceByCombo(comboId)

        val serviceIds = prescribedServices.mapNotNull { it.serviceId }
        val waitingPatientsResponse = outpatientClient.getWaitingPatientServices(mapOf("serviceIds" to serviceIds))

        val groupedServices = prescribedServices.groupBy { it.serviceId }

        val result = groupedServices.map { (serviceId, duplicates) ->
            val first = duplicates.first()
            val departments = if (waitingPatientsResponse.status == 200) {
                waitingPatientsResponse.data
                    ?.filter { it.serviceId == serviceId }
                    ?.map {
                        PatientWaitingServiceFeignResponse(
                            it.serviceId,
                            it.deptId,
                            it.deptName,
                            it.waitingPatient
                        )
                    }
                    ?: emptyList()
            } else {
                emptyList()
            }
            val additionalFees = duplicates
                .map { PrescribedServiceAdditionalFeeResponse(it.additionalFeeStep, it.additionalFee) }
                .filter { it.step != null && it.additionalFee != null }
                .distinctBy { it.step }

            first.copy(departments = departments, additionalFees = additionalFees)
        }

        return result
    }

}