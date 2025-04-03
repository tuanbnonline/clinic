package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_service_dept")
class ServiceDept(
    var siteId: Long? = null,
    var groupServiceId: Long? = null,
    var serviceId: Long? = null,
    var areaId: Long? = null,
    var deptId: Long? = null,
) : ACategory(), ICategoryCanDelete {
}