package vn.vietlife.adminservice.business.protocol.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.protocol.dto.response.ServiceTemplateDTO
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplate
import vn.vietlife.adminservice.business.protocol.repository.ServiceTemplateDetailRepository
import vn.vietlife.adminservice.business.protocol.repository.ServiceTemplateRepository
import java.util.*

@Service
class ServiceTemplateService(
    private val serviceTemplateRepository: ServiceTemplateRepository,
    private val serviceTemplateDetailRepository: ServiceTemplateDetailRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<ServiceTemplate>(serviceTemplateRepository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_TEMPLATE

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceTemplateDTO> {
        return serviceTemplateRepository.searchCommon(searchModel, pageable)
    }

    fun getByProtocol(protocolId: UUID) =
        serviceTemplateRepository.findByProtocolIdAndIsActiveTrueAndIsDeletedFalse(protocolId)

    fun getBySpeciality(specialityId: UUID) =
        serviceTemplateRepository.findBySpecialityIdAndIsActiveTrueAndIsDeletedFalse(specialityId)

    fun getById(id: UUID) = serviceTemplateRepository.findById(id)

    override fun deleteById(id: UUID): UUID {
        if (!validateDelete(id)) throw CategoryValidateException("notValidate", "Dữ liệu không hợp lệ")
        findById(id).run {
            isDeleted = true
            serviceTemplateRepository.save(this)
        }
        serviceTemplateDetailRepository.findByServiceTemplateIdAndIsActiveTrueAndIsDeletedFalse(id).forEach {
            it.isDeleted = true
            serviceTemplateDetailRepository.save(it)
        }
        return id
    }
}