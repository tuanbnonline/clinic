package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal

data class PromotionUsageLogTotalResponseDTO(
    val totalPay: BigDecimal,
    val totalDiscount: BigDecimal
)
