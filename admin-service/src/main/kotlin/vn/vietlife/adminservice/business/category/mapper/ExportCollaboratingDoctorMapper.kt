package vn.vietlife.adminservice.business.category.mapper

import vn.vietlife.adminservice.business.category.dto.response.ExportCollaboratingDoctorDTO
import vn.vietlife.utils.DateFormatUtil
import vn.vietlife.utils.NumberFormatUtil
import java.sql.ResultSet
import java.util.UUID

object ExportCollaboratingDoctorMapper {

    fun mapToExportCollaboratingDoctorDTO(
        index: Int,
        rs: ResultSet
    ): ExportCollaboratingDoctorDTO {

        val assignedRevenue = rs.getBigDecimal("assignedRevenue")
        val additionalRevenue = rs.getBigDecimal("additionalRevenue")
        val actualRevenue = rs.getBigDecimal("actualRevenue")

        return ExportCollaboratingDoctorDTO(
            index = index,

            employeeId = rs.getObject("employeeId", UUID::class.java),
            employeeCode = rs.getString("employeeCode"),
            employeeName = rs.getString("employeeName"),
            dateOfBirthString = DateFormatUtil.formatDateTimeString(
                rs.getTimestamp("dateOfBirth"),
                "dd/MM/yyyy"
            ),
            genderId = rs.getObject("genderId", UUID::class.java),
            genderName = rs.getString("genderName"),
            departmentId = rs.getObject("departmentId", UUID::class.java),
            departmentName = rs.getString("departmentName"),
            siteId = rs.getObject("siteId", UUID::class.java),
            siteName = rs.getString("siteName"),
            phone = rs.getString("phone"),
            email = rs.getString("email"),
            dateOfWorkString = DateFormatUtil.formatDateTimeString(
                rs.getTimestamp("dateOfWork"),
                "dd/MM/yyyy"
            ),
            endDateOfWorkString = DateFormatUtil.formatDateTimeString(
                rs.getTimestamp("endDateOfWork"),
                "dd/MM/yyyy"
            ),
            saleId = rs.getObject("saleId", UUID::class.java),
            saleName = rs.getString("saleName"),

            assignedRevenueString = NumberFormatUtil.formatNumber(assignedRevenue),
            additionalRevenueString = NumberFormatUtil.formatNumber(additionalRevenue),
            actualRevenueString = NumberFormatUtil.formatNumber(actualRevenue)
        )

    }

}