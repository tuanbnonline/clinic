package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategoryWithoutCodeName
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import java.util.*

@Entity
@Table(schema = "system", name = "sys_protocol_survey")
data class ProtocolSurvey(
    var protocolId: UUID? = null,
    var surveyId: UUID? = null,
    var protocolConfigId: UUID? = null,
    var surveyQuestionId: UUID? = null,
) : ACategoryWithoutCodeName(), ICategoryCanDelete