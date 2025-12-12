package vn.vietlife.pharmaservice.business.pharma.dto.response

import java.math.BigDecimal
import java.util.*

interface FeePharma {
}

interface FeePharmaResponse {
    val feeId: UUID?
    val feeNumber: String?
    val registerId: UUID?
    val serviceComboCustomerId: UUID?
    val feePaymentTotal: BigDecimal?
    val feeDiscount: BigDecimal?
    val registerCode: String?
    val patientName: String?
}

// dùng chung với feeDetail khi xuất hóa đơn nên đặt tên biến cho khớp
interface FeePharmaDetailResponse {
    val feeDetailId: UUID?
    val feeId: UUID?
    val serviceName: String?
    val serviceCode: String?
    val serviceId: UUID?
    val intoMoney: BigDecimal?
    val feeItemId: UUID?
    val price: BigDecimal?
    val quantity: Long?
    val unit: String?
}