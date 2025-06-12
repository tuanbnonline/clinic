package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime

@Entity
@Table(name = "sys_employee_partner_sale")
class EmployeePartnerSale(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,

    var partnerId: Long? = null,
    var employeeId: Long? = null,
    var startDate: LocalDateTime? = null,
    var endDate: LocalDateTime? = null,
    var facilityId: Long? = null,
    var status: Status? = null,
    override var isDeleted: Boolean? = null,
    var isActive: Boolean? = null,
) : BaseEntity(), ICategoryCanDelete {
    enum class Status {
        IN_CHARGE, NOT_IN_CHARGE
    }
}


