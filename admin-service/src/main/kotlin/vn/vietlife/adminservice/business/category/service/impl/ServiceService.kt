package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.response.ServiceDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.exception.ServiceValidationException
import vn.vietlife.adminservice.business.category.repository.ServiceGroupRepository
import vn.vietlife.adminservice.business.category.repository.ServiceRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.adminservice.business.category.entity.Service as ServiceEntity

@Service
class ServiceService(
    override val repository: ServiceRepository,
    private val serviceGroupRepository: ServiceGroupRepository,
    objectMapper: ObjectMapper,
    private val modelMapper: ModelMapper
) : ACategoryService<ServiceEntity>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE

    override fun validateCreate(entity: ServiceEntity): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    fun getServicesPriceByCombo(serviceComboId: Long) = repository.findServicePrice(serviceComboId)

    fun getServicesUnit() = repository.findServicesUnit()

    fun findServicePriceByGroup(groupId: Long, priceTypeId: Long, pageable: Pageable) =
        repository.findServicePriceByGroup(groupId, priceTypeId, pageable)

    fun getBySpeciality(speciality: Long) =
        repository.findBySpecialityAndIsDeletedFalseAndIsActiveTrue(speciality)

    fun generateCode(groupId: Long): String {
        val groupTypeCode = serviceGroupRepository.getGroupTypeName(groupId)
            ?: throw ServiceValidationException("groupTypeCodeNotFound", "Group type $groupId does not exist")
        val existCodes = repository.findExistCodeLike(groupTypeCode)
        var index = 1

        while (existCodes.contains(groupTypeCode + index)) {
            index++
        }

        return groupTypeCode + index
    }

    fun findByIdDetail(id: Long): ServiceDTO? {
        return repository.findByIdDetail(id)
    }

    fun findAllDetailByIdIn(ids: List<Long>): List<ServiceDTO> {
        val entities = repository.findAllByIdIn(ids)
        return entities.map {
            modelMapper.map(it, ServiceDTO::class.java)
        }
    }

    fun getExaminationServices() =
        repository.getExaminationServices(FixedCategoryCode.EXAMINATION_CODE.code)
}