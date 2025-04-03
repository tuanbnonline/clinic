package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "sys_employee_partner_sale")
class EmployeePartnerSale(
    var partnerId: Long? = null,
    var employeeId: Long? = null,
    var startDate: Instant? = null,
    var endDate: Instant? = null,
    var facilityId: Long? = null,
    var status: Status? = null,
) : ACategory(), ICategoryCanDelete {
    enum class Status {
        IN_CHARGE, NOT_IN_CHARGE
    }
}


