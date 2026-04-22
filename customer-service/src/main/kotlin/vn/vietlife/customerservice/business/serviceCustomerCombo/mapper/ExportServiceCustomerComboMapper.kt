package vn.vietlife.customerservice.business.serviceCustomerCombo.mapper

import vn.vietlife.core.constant.customer.CustomerPaymentStatus
import vn.vietlife.core.constant.customer.ServiceCustomerComboStatus
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.ExportServiceCustomerComboDTO
import vn.vietlife.utils.DateFormatUtil
import vn.vietlife.utils.NumberFormatUtil
import java.sql.ResultSet
import java.util.UUID

object ExportServiceCustomerComboMapper {

    fun mapToExportServiceCustomerComboDTO(
        index: Int,
        rs: ResultSet
    ): ExportServiceCustomerComboDTO {

        val status = rs.getString("status")
        val paymentStatus = rs.getString("paymentStatus")
        val priceSell = rs.getBigDecimal("priceSell")
        val contractTime = rs.getTimestamp("contractTime")
        val activeTime = rs.getTimestamp("activeTime")
        val expiredTime = rs.getTimestamp("expiredTime")
        val isActive = rs.getBoolean("isActive")

        return ExportServiceCustomerComboDTO(
            index = index,

            id = rs.getObject("id", UUID::class.java),

            customerCode = rs.getString("customerCode"),
            customerName = rs.getString("customerName"),
            customerGender = rs.getString("customerGender"),

            customerYearOfBirth = rs.getInt("customerYearOfBirth")
                .takeIf { !rs.wasNull() },

            customerFullAdd = rs.getString("customerFullAdd"),

            comboName = rs.getString("comboName"),
            comboCode = rs.getString("comboCode"),

            priceSellString = NumberFormatUtil.formatNumber(priceSell),

            employeeName = rs.getString("employeeName"),

            contractTimeString = DateFormatUtil.formatDateTimeString(
                contractTime,
                "dd/MM/yyyy"
            ),
            activeTimeString = DateFormatUtil.formatDateTimeString(
                activeTime,
                "dd/MM/yyyy"
            ),
            expiredTimeString = DateFormatUtil.formatDateTimeString(
                expiredTime,
                "dd/MM/yyyy"
            ),

            activeStatus = if (rs.wasNull() || isActive) {
                "Có hiệu lực"
            } else {
                "Không hiệu lực"
            },

            paymentStatus = getPaymentStatus(paymentStatus),

            status = getPaymentComboStatus(status)
        )
    }

    private fun getPaymentComboStatus(status: String?): String {
        return status
            ?.trim()
            ?.uppercase()
            ?.let { runCatching { ServiceCustomerComboStatus.valueOf(it) }.getOrNull() }
            ?.let {
                when (it) {
                    ServiceCustomerComboStatus.NEW -> "Mới"
                    ServiceCustomerComboStatus.EFFECTIVE -> "Đang hiệu lực"
                    ServiceCustomerComboStatus.EXPIRED -> "Hết hạn"
                }
            }
            ?: ""
    }

    private fun getPaymentStatus(status: String?): String {
        return status
            ?.trim()
            ?.uppercase()
            ?.let { runCatching { CustomerPaymentStatus.valueOf(it) }.getOrNull() }
            ?.let {
                when (it) {
                    CustomerPaymentStatus.UNPAID -> "Chưa thanh toán"
                    CustomerPaymentStatus.PAID -> "Đã thanh toán"
                    CustomerPaymentStatus.PARTIALLY_PAID -> "Thanh toán 1 phần"
                }
            }
            ?: ""
    }

}