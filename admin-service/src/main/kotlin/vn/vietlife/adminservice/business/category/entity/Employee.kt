package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(
    name = "sys_employee"
)
class Employee(
    var fullName: String? = null,
    var genderId: Long? = null,
    var dateOfBirth: Instant? = null,

    var siteId: Long? = null,
    var departmentId: Long? = null,
    var positionId: Long? = null,
    var educationLevelId: Long? = null,
    var phone: String? = null,
    var emailPersonal: String? = null,
    var dateOfWork: Instant? = null,

    var hrGroupId: Long? = null,
    var hrStatusId: Long? = null,
) : ACategory(), ICategoryCanDelete {
}