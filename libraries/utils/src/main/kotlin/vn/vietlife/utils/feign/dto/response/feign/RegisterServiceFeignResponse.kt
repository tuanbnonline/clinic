package vn.vietlife.utils.feign.dto.response.feign

import vn.vietlife.utils.constant.FeeStatus
import java.util.*

data class RegisterServiceFeignResponse(
    var id: UUID? = null,
    var siteId: UUID? = null,
    var regNum: String = "",
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var registerOrderNumber: String? = null,
    var serviceTypeId: UUID? = null,
    var serviceId: UUID? = null,
    var typePriceId: UUID? = null,
    var priceId: UUID? = null,
    var price: Double? = null,
    var quantity: Int? = null,
    var cost: Double? = null,
    var isPayBefore: Boolean? = null,
    var isCombo: Boolean? = null,
    var comboId: UUID? = null,
    var comboPrice: Double? = null,
    var isCancel: Boolean? = null,
    var isVnIns: Boolean? = null,
    var vnInsRate: Float? = null,
    var vnInsPay: Double? = null,
    var pay: Double? = null,
    var deptOrder: UUID? = null,
    var userOrder: UUID? = null,
    var areaId: UUID? = null,
    var deptService: UUID? = null,
    var userService: UUID? = null,
    var feeId: UUID? = null,
    var feeStatus: FeeStatus? = null,
    var status: String? = null,
    var isActive: Boolean = true,
) {
}