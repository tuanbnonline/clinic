package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal

interface RegisterServiceResponse {
    val serviceId: Long?
    val serviceName: String?
    val priceType: String?
    val combo: Boolean?
    val price: BigDecimal?
    val quantity: Long?
    val intoMoney: BigDecimal?
    val discount: BigDecimal?
    val costAfter: BigDecimal?
    val status: Long?
    val feeStatus: Long?
    val registerId: Long?
    val patientId: Long?
    val registerCode: String?
    val registerType: Long?
    val feeAdvance: BigDecimal?
    val comboId: Long?
}