package vn.vietlife.paymentservice.business.payment.mapper

import vn.vietlife.paymentservice.business.payment.dto.response.ExportInvoiceOrgDTO
import java.sql.ResultSet

object ExportInvoiceOrgMapper {

    fun mapToExportInvoiceOrgDTO(
        index: Int,
        rs: ResultSet
    ): ExportInvoiceOrgDTO {

        return ExportInvoiceOrgDTO(
            index = index,

            code = rs.getString("code"),
            invoiceType = rs.getString("invoiceType"),
            invoiceOrgName = rs.getString("invoiceOrgName"),
            taxNumber = rs.getString("taxNumber"),
            orgAddress = rs.getString("orgAddress"),
            representativeName = rs.getString("representativeName"),
            phoneNumber = rs.getString("phoneNumber"),
            email = rs.getString("email"),
            fax = rs.getString("fax"),
            bankNumber = rs.getString("bankNumber"),
            bankName = rs.getString("bankName"),
        )
    }

}