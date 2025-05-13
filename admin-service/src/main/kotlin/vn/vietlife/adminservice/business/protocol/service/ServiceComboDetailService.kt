package vn.vietlife.adminservice.business.protocol.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.protocol.dto.response.PrescribedServiceDTO
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import vn.vietlife.adminservice.business.protocol.repository.ServiceComboDetailRepository

@Service
class ServiceComboDetailService(
    private val serviceComboDetailRepository: ServiceComboDetailRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<ServiceComboDetail>(serviceComboDetailRepository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_COMBO_DETAIL

    fun getByCombo(comboId: Long) = serviceComboDetailRepository.findByCombo(comboId)

    fun getById(id: Long) = serviceComboDetailRepository.findById(id)

    @Transactional
    fun saveDetails(comboId: Long, serviceComboDetails: List<ServiceComboDetail>) {
        val currentServiceComboDetails =
            serviceComboDetailRepository.findByComboIdAndIsActiveTrueAndIsDeletedFalse(comboId)
        currentServiceComboDetails.forEach {
            it.isDeleted = true
        }
        serviceComboDetailRepository.saveAll(currentServiceComboDetails)

        serviceComboDetails.forEach { serviceComboDetail -> serviceComboDetail.comboId = comboId }
        serviceComboDetailRepository.saveAll(serviceComboDetails)
    }

    fun getPrescribedService(comboId: Long): List<PrescribedServiceDTO> {
        val protocolServices = serviceComboDetailRepository.findPrescribedServiceByCombo(comboId)
        return protocolServices
            .groupBy { it.serviceId }
            .map { (_, duplicates) ->
                val first = duplicates.first()
                first.copy(
                    departmentIds = duplicates
                        .flatMap { it.departmentIds }
                        .filterNotNull()
                        .distinct()
                )
            }
    }
}