package vn.vietlife.paymentservice.business.payment.dto.response

import vn.vietlife.core.constant.outpatient.RegisterTypePolicy
import vn.vietlife.paymentservice.business.payment.entity.HmsFeeDiscountDetail
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface FeeDiscountResponseDTO {
    var discountNo: String?
    var discountReason: UUID?
    var discountRefNo: String?
    var discountMethod: Long?
    var discountTotal: BigDecimal?
    var discountType: Long?
    var description: String?
    var employee: String?
    var feeDiscountTime: LocalDateTime?
    var discountId: UUID?
    var payId: UUID?
    var lstDiscountItem: List<HmsFeeDiscountDetail>?
}

interface RegisterServiceDTO {
    var registerServiceId: UUID?
    var serviceName: String?
    var priceType: String?
    var price: BigDecimal?
    var quantity: Int?
    var intoMoney: BigDecimal?
    var discount: BigDecimal?
    var discountAmount: BigDecimal?
    var realRevenue: BigDecimal?
    var regNum: String?
    var patientId: UUID?
    var registerId: UUID?
    var examId: UUID?
    var serviceDocNum: String?
    var serviceTypeId: UUID?
    var serviceId: UUID?
    var typePriceId: UUID?
    var priceId: UUID?
    var cost: BigDecimal?
    var payBefore: Boolean?
    var combo: Boolean?
    var comboId: UUID?
    var comboPrice: BigDecimal?
    var cancel: Boolean?
    var vnIns: Boolean?
    var vnInsRate: Float?
    var vnInsPay: BigDecimal?
    var pay: BigDecimal?
    var deptOrder: UUID?
    var userOrder: UUID?
    var areaId: UUID?
    var deptService: UUID?
    var userService: UUID?
    var feeId: UUID?
}

interface RegisterPolicyResponse {
    var id: UUID?
    var registerId: UUID?
    var registerDate: LocalDate?
    var typePolicy: RegisterTypePolicy?
    var refId: UUID?
    var refValue: String?
}

interface FeeDiscountSearchDataModel {
    var discountId: UUID?
    var discountNo: String?
    var customerName: String?
    var description: String?
    var discountTotal: BigDecimal?
    var discountReason: UUID?
    var discountReasonName: String?
    var discountType: Long?
    var discountMethod: Long?
    var employee: String?
}