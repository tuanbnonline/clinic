package vn.vietlife.adminservice.business.category.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class ExportCollaboratingDoctorDTO(

    var index: Int? = 0,
    var employeeId: UUID? = null,
    var employeeCode: String? = null,
    var employeeName: String? = null,

    var dateOfBirth: LocalDate? = null,
    var dateOfBirthString: String? = null,
    var genderId: UUID? = null,
    var genderName: String? = null,

    var departmentId: UUID? = null,
    var departmentName: String? = null,

    var siteId: UUID? = null,
    var siteName: String? = null,

    var phone: String? = null,
    var email: String? = null,

    var dateOfWork: LocalDate? = null,
    var endDateOfWork: LocalDate? = null,
    var dateOfWorkString: String? = null,
    var endDateOfWorkString: String? = null,

    var saleId: UUID? = null,
    var saleName: String? = null,

    var assignedRevenue: BigDecimal? = null,
    var additionalRevenue: BigDecimal? = null,
    var actualRevenue: BigDecimal? = null,
    var assignedRevenueString: String? = null,
    var additionalRevenueString: String? = null,
    var actualRevenueString: String? = null,

)
