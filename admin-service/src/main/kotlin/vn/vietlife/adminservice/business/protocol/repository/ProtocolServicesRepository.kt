package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.protocol.entity.ProtocolServices

interface ProtocolServicesRepository : JpaRepository<ProtocolServices, Long> {
    fun findByProtocolIdAndIsDeletedFalse(protocolId: Long): List<ProtocolServices>
    fun findByProtocolIdAndSpecialityAndIsDeletedFalse(protocolId: Long, speciality: Long): List<ProtocolServices>
}