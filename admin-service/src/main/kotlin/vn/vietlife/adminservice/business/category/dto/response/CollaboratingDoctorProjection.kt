package vn.vietlife.adminservice.business.category.dto.response

import com.fasterxml.jackson.annotation.JsonInclude
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface CollaboratingDoctorProjection {
    var id: UUID?
    var employeeId: UUID?
    var employeeCode: String?
    var employeeName: String?
    var dateOfBirth: LocalDate?
    var genderId: UUID?
    var genderName: String?
    var departmentId: UUID?
    var departmentName: String?
    var siteId: UUID?
    var siteName: String?
    var phone: String?
    var email: String?
    var dateOfWork: LocalDate?
    var endDateOfWork: LocalDate?
    var saleId: UUID?
    var saleName: String?

    var speciality: String?
    var specPartnerName: String?
    var educationLevel: String?
    var orgName: String?
    var saleEmployeeName: String?
    var assignedRevenue: BigDecimal?
    var additionalRevenue: BigDecimal?
    var actualRevenue: BigDecimal?
}