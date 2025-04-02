package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.audit.BaseEntity

@Entity
@Table(name = "sys_employee_specialty")
class EmployeeSpecialty(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long?,
    var employeeId: Long?,
    var specialtyId: Long?,
    override var isDeleted: Boolean,
) : BaseEntity(), ICategory {
}