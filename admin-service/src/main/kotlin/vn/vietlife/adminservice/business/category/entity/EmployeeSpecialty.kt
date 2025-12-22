package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "system", name = "sys_employee_specialty")
class EmployeeSpecialty(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID?,
    var employeeId: UUID?,
    var specialtyId: UUID?,
) : BaseEntity(), ICategory