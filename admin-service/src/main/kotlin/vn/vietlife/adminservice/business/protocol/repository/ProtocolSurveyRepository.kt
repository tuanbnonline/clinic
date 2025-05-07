package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.protocol.entity.ProtocolSurvey

interface ProtocolSurveyRepository : JpaRepository<ProtocolSurvey, Long> {
    fun findByProtocolIdAndIsDeletedFalse(protocolId: Long): List<ProtocolSurvey>
}