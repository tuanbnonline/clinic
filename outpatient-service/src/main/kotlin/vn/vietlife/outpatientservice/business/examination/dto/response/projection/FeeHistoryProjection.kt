package vn.vietlife.outpatientservice.business.examination.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDateTime

interface FeeHistoryProjection {
    val feeType: String?
    val name: String?
    val prescribeTime: LocalDateTime?
    val prescriber: String?
    val quantity: Long?
    val price: BigDecimal?
    val totalAmount: BigDecimal?
    val discountAmount: BigDecimal?
    val paymentAmount: BigDecimal?
    val paymentStatus: String?
    val feeNumber: String?
    val paymentTime: String?
    val registerServiceStatus: String?
}