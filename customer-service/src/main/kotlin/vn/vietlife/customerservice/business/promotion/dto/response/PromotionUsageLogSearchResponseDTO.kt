package vn.vietlife.customerservice.business.promotion.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class PromotionUsageLogSearchResponseDTO (
    val promotionUsageLogId: UUID?,
    val customerCode: String?,
    val customerFullName: String?,
    val customerBirthDate: LocalDate?,
    val customerAddress: String?,
    val customerPhone: String?,
    val registerCode: String?,
    val usageDate: LocalDate?,
    val receiveNumber: String?,
    val usageValue: BigDecimal?,
    val discountValue: BigDecimal?,
    val realReceiveValue: BigDecimal?,
    val voucherCode: String?,
    val customerCardCode: String?
)