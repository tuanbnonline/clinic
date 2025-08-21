package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "sys_employee_specialty")
class EmployeeSpecialty(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID?,
    var employeeId: UUID?,
    var specialtyId: UUID?,
) : BaseEntity(), ICategory {
}