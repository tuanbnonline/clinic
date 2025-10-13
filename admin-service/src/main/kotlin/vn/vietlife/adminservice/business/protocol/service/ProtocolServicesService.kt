package vn.vietlife.adminservice.business.protocol.service

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.protocol.entity.ProtocolServices
import vn.vietlife.adminservice.business.protocol.repository.ProtocolServicesRepository
import java.time.LocalDateTime
import java.util.*

@Service
class ProtocolServicesService(
    private val protocolServicesRepository: ProtocolServicesRepository
) {
    fun saveProtocolServices(
        protocolId: UUID,
        serviceGroupId: UUID,
        serviceIds: List<UUID>
    ): List<ProtocolServices> {
        val mapGroupServices = serviceIds.map { ProtocolServices(protocolId, serviceGroupId, it) }

        val protocolServiceConfigs = getByProtocolServiceGroup(protocolId, serviceGroupId)
        protocolServiceConfigs.forEach {
            it.isDeleted = true
            it.lastUpdatedAt = LocalDateTime.now()
        }
        protocolServicesRepository.saveAll(protocolServiceConfigs)

        return protocolServicesRepository.saveAll(mapGroupServices)
    }

    fun getByProtocol(protocolId: UUID) =
        protocolServicesRepository.findByProtocolIdAndIsDeletedFalse(protocolId)


    fun getByProtocolServiceGroup(protocolId: UUID, serviceGroupId: UUID) =
        protocolServicesRepository.findByProtocolIdAndServiceGroupIdAndIsDeletedFalse(protocolId, serviceGroupId)
}