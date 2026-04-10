package vn.vietlife.adminservice.business.protocol.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServiceAdditionalFeeResponse
import vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServiceDTO
import vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServicePriceResponse
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplate
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplateDetail
import vn.vietlife.adminservice.business.protocol.repository.ServiceTemplateDetailRepository
import vn.vietlife.adminservice.business.protocol.repository.ServiceTemplateRepository
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.response.PatientWaitingServiceFeignResponse
import java.util.*

@Service
class ServiceTemplateDetailService(
    private val serviceTemplateRepository: ServiceTemplateRepository,
    private val serviceTemplateDetailRepository: ServiceTemplateDetailRepository,
    private val outpatientClient: OutpatientClient,
    objectMapper: ObjectMapper,
) : ACategoryService<ServiceTemplate>(serviceTemplateRepository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_TEMPLATE_DETAIL

    fun getByTemplate(comboId: UUID) = serviceTemplateDetailRepository.findByTemplate(comboId)

    fun getById(id: UUID) = serviceTemplateDetailRepository.findById(id)

    @Transactional
    fun saveDetails(serviceTemplateId: UUID, serviceTemplateDetails: List<ServiceTemplateDetail>) {
        val currentServiceTemplateDetails =
            serviceTemplateDetailRepository.findByServiceTemplateIdAndIsActiveTrueAndIsDeletedFalse(serviceTemplateId)
        currentServiceTemplateDetails.forEach {
            it.isDeleted = true
        }
        serviceTemplateDetailRepository.saveAll(currentServiceTemplateDetails)

        serviceTemplateDetails.forEach { serviceTemplateDetail ->
            serviceTemplateDetail.serviceTemplateId = serviceTemplateId
        }
        serviceTemplateDetailRepository.saveAll(serviceTemplateDetails)
    }

    fun getPrescribedService(templateId: UUID, registerTypeId: UUID): List<PrescribedServiceDTO> {
        val prescribedServices =
            serviceTemplateDetailRepository.findPrescribedServiceByTemplate(templateId, registerTypeId)

        var groupedServices = prescribedServices
            .groupBy { it.serviceId }
            .map { (_, duplicates) ->
                val first = duplicates.first()

                val prices = duplicates
                    .map { PrescribedServicePriceResponse(it.priceTypeId, it.price, it.isDefault) }
                    .distinctBy { it.priceTypeId }

                val additionalFees = duplicates
                    .map { PrescribedServiceAdditionalFeeResponse(it.additionalFeeStep, it.additionalFee) }
                    .filter { it.step != null && it.additionalFee != null }
                    .distinctBy { it.step }

                val defaultPrice = prices.find { it.isDefault == true } ?: prices.firstOrNull()

                first.copy(
                    prices = prices,
                    price = defaultPrice?.price,
                    priceTypeId = defaultPrice?.priceTypeId,
                    additionalFees = additionalFees
                )
            }

        val serviceIds = groupedServices.mapNotNull { it.serviceId }
        val waitingPatientsResponse = outpatientClient.getWaitingPatientServices(mapOf("serviceIds" to serviceIds))

        if (waitingPatientsResponse.status == 200) {
            val waitingByServiceId = waitingPatientsResponse.data
                ?.map { PatientWaitingServiceFeignResponse(it.serviceId, it.deptId, it.deptName, it.waitingPatient) }
                ?.groupBy { it.serviceId } ?: emptyMap()

            groupedServices = groupedServices.map { service ->
                val departments = waitingByServiceId[service.serviceId] ?: emptyList()
                service.copy(departments = departments)
            }
        }

        return groupedServices
    }
}