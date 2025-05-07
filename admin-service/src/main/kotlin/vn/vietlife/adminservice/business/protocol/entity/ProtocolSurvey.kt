package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategoryWithoutCodeName
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete

@Entity
@Table(name = "sys_protocol_survey")
data class ProtocolSurvey(
    var protocolId: Long? = null,
    var surveyId: Long? = null,
    var protocolConfigId: Long? = null,
    var surveyQuestionId: Long? = null,
) : ACategoryWithoutCodeName(), ICategoryCanDelete {
}