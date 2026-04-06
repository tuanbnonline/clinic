package vn.vietlife.paymentservice.business.payment.dto.response

import com.fasterxml.jackson.annotation.JsonProperty
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface RegisterServiceResponse {
    val serviceId: UUID? //là id của registerService
    val serviceName: String?
    val priceType: String?

    @get:JsonProperty("isCombo")
    val combo: Boolean?
    val price: BigDecimal?
    val additionalFee: BigDecimal?
    val quantity: Long?
    val intoMoney: BigDecimal?
    val discount: BigDecimal?
    val costAfter: BigDecimal?
    val status: RegisterServiceStatus?
    val feeStatus: FeeStatus?
    val registerId: UUID?
    val patientId: UUID?
    val registerCode: String?
    val registerType: UUID?
    val feeAdvance: BigDecimal?
    val comboId: UUID?
    @JsonProperty("sId")
    fun getSId(): UUID?  // là serviceId
    val typePriceId: UUID?
    val feeIsCancel: Boolean?
    val feeNumber: String?
    val cancelNo: String?
    val insuranceAmount: BigDecimal?
    val feeDate: LocalDate?
    val feeId: String?
    val payBefore: Boolean?
}