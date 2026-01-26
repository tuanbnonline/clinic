package vn.vietlife.outpatientservice.business.register.dto.request

import vn.vietlife.core.constant.outpatient.RegisterServiceSource
import java.math.BigDecimal
import java.util.*

class PrescribedService(
    var registerServiceId: UUID? = null,
    var regNum: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var registerOrderId: UUID? = null,
    var registerOrderNumber: String? = null,
    var serviceTypeId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var typePriceId: UUID? = null,
    var price: BigDecimal? = null,
    var priceId: UUID? = null,
    var quantity: Int? = null,
    var additionalFee: BigDecimal? = null,
    var cost: BigDecimal? = null,
    var isCombo: Boolean? = null,
    var comboId: UUID? = null,
    var deptOrder: UUID? = null,
    var userOrder: UUID? = null,
    var areaId: UUID? = null,
    var deptService: UUID? = null,
    var userService: UUID? = null,
    var feeId: UUID? = null,
    var source: RegisterServiceSource? = null,
    var isDeleted: Boolean? = null,
)