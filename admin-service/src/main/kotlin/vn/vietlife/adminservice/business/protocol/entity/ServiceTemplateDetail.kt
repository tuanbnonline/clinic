package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategoryWithoutCodeName
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete
import java.util.*

@Entity
@Table(schema = "system", name = "sys_service_template_detail")
data class ServiceTemplateDetail(
    var serviceTemplateId: UUID? = null,
    var serviceId: UUID? = null,
    var quantity: Int? = null,
) : ACategoryWithoutCodeName(), ICategoryCanDelete