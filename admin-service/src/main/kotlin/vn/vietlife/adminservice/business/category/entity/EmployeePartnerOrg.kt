package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_employee_partner_org")
class EmployeePartnerOrg(
    var partnerId: Long? = null,
    var orgId: Long? = null,
    var specId: Long? = null,
) : ACategory(), ICategory {
}