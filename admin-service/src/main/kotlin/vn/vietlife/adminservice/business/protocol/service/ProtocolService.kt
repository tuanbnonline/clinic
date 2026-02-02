package vn.vietlife.adminservice.business.protocol.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.protocol.dto.response.ProtocolDTO
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import vn.vietlife.adminservice.business.protocol.repository.ProtocolConfigRepository
import vn.vietlife.adminservice.business.protocol.repository.ProtocolRepository
import java.util.*

@Service
class ProtocolService(
    private val protocolRepository: ProtocolRepository,
    private val protocolConfigRepository: ProtocolConfigRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<Protocol>(protocolRepository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PROTOCOL

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ProtocolDTO> {
        return protocolRepository.searchCommon(searchModel, pageable)
    }

    fun getAllActive() = protocolRepository.findByIsActiveTrueAndIsDeletedFalse()

    fun getById(id: UUID) = protocolRepository.findByIdAndIsDeletedFalse(id)

    fun getBySpecialty(specialtyId: UUID) =
        protocolRepository.findBySpecialtyIdAndIsActiveTrueAndIsDeletedFalse(specialtyId)

    fun getByType(typeId: UUID) = protocolRepository.findByTypeIdAndIsActiveTrueAndIsDeletedFalse(typeId)

    override fun deleteById(id: UUID): UUID {
        if (!validateDelete(id)) throw CategoryValidateException("notValidate", "Dữ liệu không hợp lệ")
        findById(id).run {
            isDeleted = true
            protocolRepository.save(this)
        }
        protocolConfigRepository.findByProtocolIdAndIsActiveTrueAndIsDeletedFalseOrderByOrderNum(id).forEach {
            it.isDeleted = true
            protocolConfigRepository.save(it)
        }
        return id
    }

    fun getServiceProtocols(serviceId: UUID) = protocolRepository.findServiceProtocols(serviceId)
}