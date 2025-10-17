package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.protocol.entity.ProtocolServices
import java.util.*

interface ProtocolServicesRepository : JpaRepository<ProtocolServices, UUID> {
    fun findByProtocolIdAndIsDeletedFalse(protocolId: UUID): List<ProtocolServices>
    fun findByProtocolIdAndServiceGroupIdAndIsDeletedFalse(protocolId: UUID, serviceGroupId: UUID): List<ProtocolServices>
}