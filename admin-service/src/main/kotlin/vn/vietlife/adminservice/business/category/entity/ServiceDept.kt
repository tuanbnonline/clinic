package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "sys_service_dept")
class ServiceDept(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,

    var siteId: UUID? = null,
    var groupServiceId: UUID? = null,
    var serviceId: UUID? = null,
    var areaId: UUID? = null,
    var deptId: UUID? = null,
    override var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
) : BaseEntity(), ICategoryCanDelete {
}