package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

interface FeeDiscountResponseDTO {
    var discountNo: String?
    var discountReason: Long?
    var discountRefNo: String?
    var discountMethod: Long?
    var discountTotal: BigDecimal?
    var discountType: Long?
    var description: String?
    var employee: String?
    var feeDiscountTime: LocalDateTime?
    var discountId: Long?
    var lstDiscountItem: List<Long>?
}

interface RegisterServiceDTO {
    var registerServiceId: Long?
    var serviceName: String?
    var priceType: String?
    var price: Double?
    var quantity: Int?
    var intoMoney: Double?
    var discount: Double?
    var discountAmount: Double?
    var realRevenue: Double?
    var regNum: String?
    var patientId: Long?
    var registerId: Long?
    var examId: Long?
    var serviceDocNum: String?
    var serviceTypeId: Long?
    var serviceId: Long?
    var typePriceId: Long?
    var priceId: Long?
    var cost: Double?
    var payBefore: Boolean?
    var combo: Boolean?
    var comboId: Long?
    var comboPrice: Double?
    var cancel: Boolean?
    var vnIns: Boolean?
    var vnInsRate: Float?
    var vnInsPay: Double?
    var pay: Double?
    var deptOrder: Long?
    var userOrder: Long?
    var areaId: Long?
    var deptService: Long?
    var userService: Long?
    var feeId: Long?
}

interface RegisterPolicyResponse {
    var registerId: Long?
    var registerDate: LocalDate?
    var comboId: Long?
    var voucherSerialId: Long?
    var promotionId: Long?
    var memberCardId: Long?
    var voucherSerial: String?
}

interface FeeDiscountSearchDataModel {
    var discountId: Long?
    var customerName: String?
    var description: String?
    var discountTotal: BigDecimal?
    var discountReason: Long?
    var discountReasonName: String?
    var discountType: Long?
    var employee: String?
}