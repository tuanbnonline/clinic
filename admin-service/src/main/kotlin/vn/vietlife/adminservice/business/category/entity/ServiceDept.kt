package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_service_dept")
class ServiceDept(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,

    var siteId: Long? = null,
    var groupServiceId: Long? = null,
    var serviceId: Long? = null,
    var areaId: Long? = null,
    var deptId: Long? = null,
    override var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
) : BaseEntity(), ICategoryCanDelete {
}