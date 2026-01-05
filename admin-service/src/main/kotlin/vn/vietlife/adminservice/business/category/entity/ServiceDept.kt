package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "SERVICE_DEPT", name = "Dịch vụ phòng ban")
@Entity
@Table(schema = "system", name = "sys_service_dept")
class
ServiceDept(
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
) : BaseEntity(), ICategoryCanDelete