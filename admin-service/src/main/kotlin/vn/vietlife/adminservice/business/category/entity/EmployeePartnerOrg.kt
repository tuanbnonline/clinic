package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate

@Entity
@Table(name = "sys_employee_partner_org")
class EmployeePartnerOrg(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    var partnerId: Long? = null,
    var orgId: Long? = null,
    var specId: Long? = null,
    var startDate: LocalDate? = null,
    var endDate: LocalDate? = null,
    var positionId: Long? = null,
    val description: String? = null,
    override var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
) : BaseEntity(), ICategoryCanDelete {
}