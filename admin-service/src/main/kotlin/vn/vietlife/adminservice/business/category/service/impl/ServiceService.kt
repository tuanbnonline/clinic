package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.repository.ServiceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.entity.Service as ServiceEntity

@Service
class ServiceService(
    repository: ServiceRepository,
    objectMapper: ObjectMapper,
    private val serviceRepository: ServiceRepository
) : ACategoryService<ServiceEntity>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE

    fun getServicesPriceByCombo(serviceComboId: Long) = serviceRepository.findServicePrice(serviceComboId)

    fun getServicesUnit() = serviceRepository.findServicesUnit()

    fun findServicePriceByGroup(groupId: Long, priceTypeId: Long, pageable: Pageable) =
        serviceRepository.findServicePriceByGroup(groupId, priceTypeId, pageable)

    fun getBySpeciality(speciality: Long) =
        serviceRepository.findBySpecialityAndIsDeletedFalseAndIsActiveTrue(speciality)
}