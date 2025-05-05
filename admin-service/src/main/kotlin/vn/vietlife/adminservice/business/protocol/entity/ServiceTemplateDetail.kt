package vn.vietlife.adminservice.business.protocol.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.entity.ACategoryWithoutCodeName
import vn.vietlife.adminservice.business.category.entity.ICategoryCanDelete

@Entity
@Table(name = "sys_service_template_detail")
data class ServiceTemplateDetail(
    var serviceTemplateId: Long? = null,
    var serviceId: Long? = null,
    var quantity: Int? = null,
) : ACategoryWithoutCodeName(), ICategoryCanDelete {
}