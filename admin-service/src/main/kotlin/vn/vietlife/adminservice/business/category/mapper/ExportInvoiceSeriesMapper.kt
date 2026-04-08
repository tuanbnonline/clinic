package vn.vietlife.adminservice.business.category.mapper

import vn.vietlife.adminservice.business.category.dto.response.ExportInvoiceSeriesDTO
import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import vn.vietlife.utils.DateFormatUtil
import java.sql.ResultSet
import java.util.UUID

object ExportInvoiceSeriesMapper {

    fun mapToExportInvoiceSeriesDTO(
        index: Int,
        rs: ResultSet
    ): ExportInvoiceSeriesDTO {

        val status = rs.getString("status")
        val invoiceTypeEnum = rs.getString("invoiceType")

        return ExportInvoiceSeriesDTO(
            index = index,

            seriesId = rs.getObject("seriesId", UUID::class.java),
            siteId = rs.getObject("siteId", UUID::class.java),

            invoiceType = getInvoiceTypeName(invoiceTypeEnum),

            symbol = rs.getString("symbol"),

            startNo = rs.getInt("startNo").takeIf { !rs.wasNull() },
            endNo = rs.getInt("endNo").takeIf { !rs.wasNull() },
            currentNo = rs.getInt("currentNo").takeIf { !rs.wasNull() },

            statusString = getInvoiceSeriesStatus(status),

            siteName = rs.getString("siteName"),

            createdAtString = DateFormatUtil.formatDateTimeString(
                rs.getTimestamp("createdAt"),
                "dd/MM/yyyy"
            ),

            invoiceOrgName = rs.getString("invoiceOrgName"),
            invoiceOrgId = rs.getObject("invoiceOrgId", UUID::class.java),

            priority = rs.getBoolean("priority")
                .takeIf { !rs.wasNull() }
        )
    }

    private fun getInvoiceSeriesStatus(status: String?): String {
        return status
            ?.trim()
            ?.uppercase()
            ?.let { runCatching { InvoiceSeriesStatus.valueOf(it) }.getOrNull() }
            ?.value
            ?: ""
    }

    private fun getInvoiceTypeName(type: String?): String {
        return type
            ?.trim()
            ?.uppercase()
            ?.let { runCatching { InvoiceType.valueOf(it) }.getOrNull() }
            ?.value
            ?: ""
    }
}