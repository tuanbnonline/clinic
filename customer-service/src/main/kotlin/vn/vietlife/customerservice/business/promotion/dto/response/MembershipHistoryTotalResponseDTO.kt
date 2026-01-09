package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal

data class MembershipHistoryTotalResponseDTO(
    val totalCustomerPay: BigDecimal,
    val totalCustomerDiscount: BigDecimal
)
