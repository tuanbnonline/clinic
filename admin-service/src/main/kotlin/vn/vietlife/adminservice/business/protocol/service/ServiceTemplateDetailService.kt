package vn.vietlife.adminservice.business.protocol.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServiceDTO
import vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServicePriceResponse
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplate
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplateDetail
import vn.vietlife.adminservice.business.protocol.repository.ServiceTemplateDetailRepository
import vn.vietlife.adminservice.business.protocol.repository.ServiceTemplateRepository
import java.util.*

@Service
class ServiceTemplateDetailService(
    private val serviceTemplateRepository: ServiceTemplateRepository,
    private val serviceTemplateDetailRepository: ServiceTemplateDetailRepository,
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
        return prescribedServices
            .groupBy { it.serviceId }
            .map { (_, duplicates) ->
                val first = duplicates.first()

                val prices = duplicates.map {
                    PrescribedServicePriceResponse(
                        priceTypeId = it.priceTypeId,
                        price = it.price,
                        isDefault = it.isDefault,
                    )
                }.distinctBy { it.priceTypeId }

                val default = prices.find { it.isDefault == true }
                    ?: prices.firstOrNull()

                first.copy(
                    departmentIds = duplicates
                        .flatMap { it.departmentIds }
                        .filterNotNull()
                        .distinct(),
                    prices = prices,
                    price = default?.price,
                    priceTypeId = default?.priceTypeId,
                )
            }
    }

}