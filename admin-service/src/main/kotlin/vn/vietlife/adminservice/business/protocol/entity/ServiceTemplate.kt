package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategory
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import java.util.*

@Entity
@Table(schema = "system", name = "sys_service_template")
data class ServiceTemplate(
    var specialityId: UUID? = null,
    var protocolId: UUID? = null,
    var private: Boolean? = null,
    var owner: UUID? = null,
) : ACategory(), ICategoryCanDelete