package vn.vietlife.adminservice.business.category.dto.response

import java.time.LocalDate
import java.util.*

interface CollaboratingDoctorProjection {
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
}