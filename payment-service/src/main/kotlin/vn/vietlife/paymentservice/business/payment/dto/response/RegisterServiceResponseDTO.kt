package vn.vietlife.paymentservice.business.payment.dto.response

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeStatus
import java.math.BigDecimal
import java.util.*


data class RegisterServiceResponseDTO(
    val serviceId: UUID? = null,
    val serviceName: String? = null,
    val priceType: String? = null,
    val isCombo: Boolean? = null,
    val price: BigDecimal? = null,
    val quantity: Long? = null,
    val additionalFee: BigDecimal? = null,
    val intoMoney: BigDecimal? = null,
    val discount: BigDecimal? = null,
    val costAfter: BigDecimal? = null,
    val status: RegisterServiceStatus? = null,
    val registerId: UUID? = null,
    val patientId: UUID? = null,
    val registerCode: String? = null,
    val registerType: UUID? = null,
    val paymentMethodId: UUID? = null,
    val revenueType: String? = null,
    val discountDetailId: UUID? = null,
    val comboId: UUID? = null,
    val sId: UUID? = null,
    val priceId: UUID? = null,
    val insuranceAmount: BigDecimal? = null,
    val pacsCode: String? = null,
)