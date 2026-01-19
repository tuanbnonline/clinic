package vn.vietlife.paymentservice.business.payment.dto.request

import jakarta.validation.constraints.DecimalMin
import java.math.BigDecimal
import java.util.*

data class RegisterServiceRequestDTO(
    var registerServiceId: UUID? = null,
    var serviceName: String? = null,
    var priceType: String? = null,
    @field:DecimalMin("0", message = "Giá tiền không được âm")
    var price: BigDecimal? = null,
    var quantity: Int? = null,
    @field:DecimalMin("0", message = "Thành tiền không được âm")
    var intoMoney: BigDecimal? = null,
    @field:DecimalMin("0", message = "Giảm giá không được âm")
    var discount: BigDecimal? = null,
    @field:DecimalMin("0", message = "Số tiền giảm giá không được âm")
    var discountAmount: BigDecimal? = null,
    @field:DecimalMin("0", message = "Doanh thu thực tế không được âm")
    var realRevenue: BigDecimal? = null,
    var regNum: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var serviceDocNum: String? = null,
    var serviceTypeId: UUID? = null,
    var serviceId: UUID? = null,
    var typePriceId: UUID? = null,
    var priceId: UUID? = null,
    @field:DecimalMin("0", message = "Chi phí không được âm")
    var cost: BigDecimal? = null,
    var comboId: UUID? = null,
    @field:DecimalMin("0", message = "Giá combo không được âm")
    var comboPrice: BigDecimal? = null,
    var vnInsRate: Float? = null,
    @field:DecimalMin("0", message = "Số tiền BHYT thanh toán không được âm")
    var vnInsPay: BigDecimal? = null,
    @field:DecimalMin("0", message = "Số tiền thanh toán không được âm")
    var pay: BigDecimal? = null,
    var deptOrder: UUID? = null,
    var userOrder: UUID? = null,
    var areaId: UUID? = null,
    var deptService: UUID? = null,
    var userService: UUID? = null,
    var discountReason: UUID? = null,
    var discountType: UUID? = null,
    var discountMethod: UUID? = null,
    var description: String? = null,
    var discountRef: UUID? = null,
    var discountRefNo: String? = null,
)