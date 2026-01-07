package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal

interface MembershipHistoryTotalProjectionDTO {
    val totalCustomerPay: BigDecimal?
    val totalCustomerDiscount: BigDecimal?
}