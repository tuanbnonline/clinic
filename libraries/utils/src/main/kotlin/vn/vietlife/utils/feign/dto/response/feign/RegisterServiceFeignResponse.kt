package vn.vietlife.utils.feign.dto.response.feign

import jakarta.persistence.Column
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.FeeStatusEnumType
import vn.vietlife.core.config.enum.RegisterOrderTypeEnumType
import vn.vietlife.core.config.enum.RegisterServiceSourceEnumType
import vn.vietlife.core.config.enum.RegisterServiceStatusEnumType
import vn.vietlife.core.constant.outpatient.RegisterOrderType
import vn.vietlife.core.constant.outpatient.RegisterServiceSource
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeStatus
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

data class RegisterServiceFeignResponse(
    var id: UUID? = null,
    var siteId: UUID? = null,
    var regNum: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var registerOrderNumber: String? = null,
    var registerOrderId: UUID? = null,
    var extraRegisterOrderId: UUID? = null,//Tach phieu gui ngoai
    @Type(RegisterOrderTypeEnumType::class)
    @Column(columnDefinition = "hms.register_order_type")
    var orderType: RegisterOrderType? = null,
    var serviceTypeId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var typePriceId: UUID? = null,
    var priceId: UUID? = null,
    var price: BigDecimal? = null,
    var quantity: Int? = null,
    var additionalFee: BigDecimal? = null,
    var cost: BigDecimal? = null,
    var isPayBefore: Boolean? = null,
    var isCombo: Boolean? = null,
    var comboId: UUID? = null,
    var comboPrice: BigDecimal? = null,
    var isCancel: Boolean? = null,
    var isVnIns: Boolean? = null,
    var vnInsRate: Double? = null,
    var vnInsPay: BigDecimal? = null,
    var pay: BigDecimal? = null,
    var deptOrder: UUID? = null,
    var userOrder: UUID? = null,
    var areaId: UUID? = null,
    var deptService: UUID? = null,
    var userService: UUID? = null,
    var feeId: UUID? = null,
    @Type(RegisterServiceStatusEnumType::class)
    @Column(columnDefinition = "hms.register_service_status")
    var status: RegisterServiceStatus? = null,

    @Type(FeeStatusEnumType::class)
    @Column(columnDefinition = "hms.fee_status")
    var feeStatus: FeeStatus? = FeeStatus.UNPAID,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var isFilm: Boolean? = false,
    var startTime: LocalDateTime? = null,
    var confirmAt: LocalDateTime? = null,
    var userConfirm: UUID? = null,
    @Type(RegisterServiceSourceEnumType::class)
    @Column(columnDefinition = "hms.register_service_source")
    var source: RegisterServiceSource? = null,
    var deptType: UUID? = null,
    var pacsCode: String? = null,
    var requestCancel: Boolean? = false,
    var isContract: Boolean? = false,
)

enum class OrderType {
    BY_REGISTER,
    BY_PATIENT
}