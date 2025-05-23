package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "sys_employee_partner_sale")
class EmployeePartnerSale(
    var partnerId: Long? = null,
    var employeeId: Long? = null,
    var startDate: LocalDateTime? = null,
    var endDate: LocalDateTime? = null,
    var facilityId: Long? = null,
    var status: Status? = null,
) : ACategory(), ICategoryCanDelete {
    enum class Status {
        IN_CHARGE, NOT_IN_CHARGE
    }
}


