package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.LocalDate

@Entity
@Table(
    name = "sys_employee"
)
class Employee(
    var fullName: String? = null,
    var genderId: Long? = null,
    var dateOfBirth: LocalDate? = null,

    var siteId: Long? = null,
    var departmentId: Long? = null,
    var positionId: Long? = null,
    var educationLevelId: Long? = null,
    var phone: String? = null,
    var emailPersonal: String? = null,
    var emailWork: String? = null,
    var dateOfWork: LocalDate? = null,
    var endDateOfWork: LocalDate? = null,

    var hrGroupId: Long? = null,
    var hrStatusId: Long? = null,
) : ACategory() {
}