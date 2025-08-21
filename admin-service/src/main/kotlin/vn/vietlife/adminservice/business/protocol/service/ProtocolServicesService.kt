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
        speciality: UUID,
        serviceIds: List<UUID>
    ): List<ProtocolServices> {
        val mapSpecialityServices = serviceIds.map { ProtocolServices(protocolId, speciality, it) }

        val protocolServiceConfigs = getByProtocolSpecialityServices(protocolId, speciality)
        protocolServiceConfigs.forEach {
            it.isDeleted = true
            it.lastUpdatedAt = LocalDateTime.now()
        }
        protocolServicesRepository.saveAll(protocolServiceConfigs)

        return protocolServicesRepository.saveAll(mapSpecialityServices)
    }

    fun getByProtocolServices(protocolId: UUID) =
        protocolServicesRepository.findByProtocolIdAndIsDeletedFalse(protocolId)


    fun getByProtocolSpecialityServices(protocolId: UUID, speciality: UUID) =
        protocolServicesRepository.findByProtocolIdAndSpecialityAndIsDeletedFalse(protocolId, speciality)
}