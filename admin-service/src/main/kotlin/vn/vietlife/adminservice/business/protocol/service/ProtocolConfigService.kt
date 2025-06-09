package vn.vietlife.adminservice.business.protocol.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.protocol.entity.ProtocolConfig
import vn.vietlife.adminservice.business.protocol.repository.ProtocolConfigRepository

@Service
class ProtocolConfigService(
    private val protocolConfigRepository: ProtocolConfigRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<ProtocolConfig>(protocolConfigRepository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PROTOCOL_CONFIG

    fun getByProtocol(protocolId: Long) =
        protocolConfigRepository.findByProtocolIdAndIsActiveTrueAndIsDeletedFalseOrderByOrderNum(protocolId)

    fun getById(id: Long) = protocolConfigRepository.findById(id)
}