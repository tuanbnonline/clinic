package vn.vietlife.adminservice.business.protocol.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import vn.vietlife.adminservice.business.protocol.repository.ServiceComboDetailRepository


@Service
class ServiceComboDetailService(
    private val serviceComboDetailRepository: ServiceComboDetailRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<ServiceComboDetail>(serviceComboDetailRepository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.CATEGORY

    fun getByCombo(comboId: Long) = serviceComboDetailRepository.findByComboIdAndIsActiveTrueAndIsDeletedFalse(comboId)

    fun getById(id: Long) = serviceComboDetailRepository.findById(id)
}