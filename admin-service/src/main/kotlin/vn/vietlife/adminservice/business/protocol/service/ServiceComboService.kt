package vn.vietlife.adminservice.business.protocol.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.protocol.dto.response.ServiceComboDTO
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo
import vn.vietlife.adminservice.business.protocol.repository.ServiceComboDetailRepository
import vn.vietlife.adminservice.business.protocol.repository.ServiceComboRepository
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class ServiceComboService(
    private val serviceComboRepository: ServiceComboRepository,
    private val serviceComboDetailRepository: ServiceComboDetailRepository,
    objectMapper: ObjectMapper,
    private val requestUtils: RequestUtils,
) : ACategoryService<ServiceCombo>(serviceComboRepository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SERVICE_COMBO

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceComboDTO> {
        val siteIdLogin = requestUtils.getSiteId()
        return serviceComboRepository.searchCommonCustom(siteIdLogin, searchModel, pageable)
    }

    fun getByProtocol(protocolId: UUID) =
        serviceComboRepository.findByProtocolIdAndIsActiveTrueAndIsDeletedFalse(protocolId)

    fun getById(id: UUID) = serviceComboRepository.findById(id)

    override fun deleteById(id: UUID): UUID {
        if (!validateDelete(id)) throw CategoryValidateException("notValidate", "Dữ liệu không hợp lệ")
        findById(id).run {
            isDeleted = true
            serviceComboRepository.save(this)
        }
        serviceComboDetailRepository.findByComboIdAndIsActiveTrueAndIsDeletedFalse(id).forEach {
            it.isDeleted = true
            serviceComboDetailRepository.save(it)
        }
        return id
    }
}