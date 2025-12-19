package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.sercurity.resource.ResourceDef
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "EMPLOYEE", name = "Danh mục nhân viên")
@Entity
@Table(schema = "system", name = "sys_employee")
class Employee(
    var fullName: String? = null,
    var genderId: UUID? = null,
    var dateOfBirth: LocalDate? = null,

    var siteId: UUID? = null,
    var departmentId: UUID? = null,
    var positionId: UUID? = null,
    var proTitleId: UUID? = null,
    var educationLevelId: UUID? = null,
    var phone: String? = null,
    var emailPersonal: String? = null,
    var emailWork: String? = null,
    var dateOfWork: LocalDate? = null,
    var endDateOfWork: LocalDate? = null,

    var hrGroupId: UUID? = null,
    var hrStatusId: UUID? = null,
) : ACategory()