package vn.vietlife.paymentservice.business.payment.dto.response

import java.time.LocalDateTime


data class RegisterServiceResponseDTO(
    var id: Long? = null,
    var siteId: Long? = null,
    var regNum: String? = null,
    var patientId: Long? = null,
    var registerId: Long? = null,
    var examId: Long? = null,
    var serviceDocNum: String? = null,
    var serviceTypeId: Long? = null,
    var serviceId: Long? = null,
    var typePriceId: Long? = null,
    var priceId: Long? = null,
    var price: Double? = null,
    var quantity: Int? = null,
    var cost: Double? = null,
    var isPayBefore: Boolean? = null,
    var isCombo: Boolean? = null,
    var comboId: Long? = null,
    var comboPrice: Double? = null,
    var isCancel: Boolean? = null,
    var isVnIns: Boolean? = null,
    var vnInsRate: Float? = null,
    var vnInsPay: Double? = null,
    var pay: Double? = null,
    var deptOrder: Long? = null,
    var userOrder: Long? = null,
    var areaId: Long? = null,
    var deptService: Long? = null,
    var userService: Long? = null,
    var feeId: Long? = null,
//    var createAt: LocalDateTime? = null,
//    var createBy: Long? = null,
//    var lastUpdatedAt: LocalDateTime? = null,
//    var lastUpdateBy: Long? = null,
//    var isActive: Boolean = true,
//    var isDeleted: Boolean = false,
) {
}