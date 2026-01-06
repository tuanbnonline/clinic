package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "EMPLOYEE_PARTNER_ORG", name = "Đối tác tổ chức nhân viên")
@Entity
@Table(schema = "system", name = "sys_employee_partner_org")
class EmployeePartnerOrg(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var partnerId: UUID? = null,
    var orgId: UUID? = null,
    var specId: UUID? = null,
    var startDate: LocalDate? = null,
    var endDate: LocalDate? = null,
    var positionId: UUID? = null,
    val description: String? = null,
    override var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
) : BaseEntity(), ICategoryCanDelete