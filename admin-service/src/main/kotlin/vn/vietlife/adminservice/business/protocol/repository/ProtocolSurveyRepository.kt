package vn.vietlife.adminservice.business.protocol.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.protocol.entity.ProtocolSurvey
import java.util.*

interface ProtocolSurveyRepository : JpaRepository<ProtocolSurvey, UUID> {
    fun findByProtocolIdAndIsDeletedFalse(protocolId: UUID): List<ProtocolSurvey>
}