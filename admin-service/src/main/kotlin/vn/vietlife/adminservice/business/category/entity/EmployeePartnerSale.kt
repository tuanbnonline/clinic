package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "sys_employee_partner_sale")
class EmployeePartnerSale(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var partnerId: UUID? = null,
    var employeeId: UUID? = null,
    var startDate: LocalDate? = null,
    var endDate: LocalDate? = null,
    var facilityId: UUID? = null,
    var status: Status? = null,
    val description: String? = null,
    override var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
) : BaseEntity(), ICategoryCanDelete {
    enum class Status {
        IN_CHARGE, NOT_IN_CHARGE
    }
}


