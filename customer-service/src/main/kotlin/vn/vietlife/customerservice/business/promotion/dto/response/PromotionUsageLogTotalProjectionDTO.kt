package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal

interface PromotionUsageLogTotalProjectionDTO {
    val totalPay: BigDecimal?
    val totalDiscount: BigDecimal?
}