package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.utils.mapper.ExcelColumn
import vn.vietlife.utils.mapper.FormatDate
import vn.vietlife.utils.mapper.FormatNumber
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class ExportCollaboratingDoctorDTO(

    var index: Int? = 0,

    @ExcelColumn("employeeId")
    var employeeId: UUID? = null,
    @ExcelColumn("employeeCode")
    var employeeCode: String? = null,
    @ExcelColumn("employeeName")
    var employeeName: String? = null,

    @ExcelColumn("dateOfBirth")
    var dateOfBirth: LocalDate? = null,
    @ExcelColumn("dateOfBirth")
    @FormatDate
    var dateOfBirthString: String? = null,
    @ExcelColumn("genderId")
    var genderId: UUID? = null,
    @ExcelColumn("genderName")
    var genderName: String? = null,
    @ExcelColumn("departmentId")
    var departmentId: UUID? = null,
    @ExcelColumn("departmentName")
    var departmentName: String? = null,
    @ExcelColumn("siteId")
    var siteId: UUID? = null,
    @ExcelColumn("siteName")
    var siteName: String? = null,
    @ExcelColumn("phone")
    var phone: String? = null,
    @ExcelColumn("email")
    var email: String? = null,
    @ExcelColumn("dateOfWork")
    var dateOfWork: LocalDate? = null,
    @ExcelColumn("endDateOfWork")
    var endDateOfWork: LocalDate? = null,
    @ExcelColumn("dateOfWork")
    @FormatDate
    var dateOfWorkString: String? = null,
    @ExcelColumn("endDateOfWork")
    @FormatDate
    var endDateOfWorkString: String? = null,
    @ExcelColumn("saleId")
    var saleId: UUID? = null,
    @ExcelColumn("saleName")
    var saleName: String? = null,

    @ExcelColumn("assignedRevenue")
    var assignedRevenue: BigDecimal? = null,

    @ExcelColumn("additionalRevenue")
    var additionalRevenue: BigDecimal? = null,

    @ExcelColumn("actualRevenue")
    var actualRevenue: BigDecimal? = null,

    @ExcelColumn("assignedRevenue")
    @FormatNumber
    var assignedRevenueString: String? = null,

    @ExcelColumn("additionalRevenue")
    @FormatNumber
    var additionalRevenueString: String? = null,

    @ExcelColumn("actualRevenue")
    @FormatNumber
    var actualRevenueString: String? = null,

)
