package vn.vietlife.utils.feign.dto.response

import java.time.LocalDateTime

data class RegisterServiceFeignResponse(
    var id: Long? = null,
    var siteId: Long? = null,
    var regNum: String = "",
    var patientId: Long? = null,
    var registerId: Long? = null,
    var examId: Long? = null,
    var serviceDocNum: String? = null,
    var serviceTypeId: Long = 0,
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
    var status: RegisterServiceStatus? = null,
    var createAt: LocalDateTime = LocalDateTime.now(),
    var createBy: Long = 0,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: Long? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
) {
    enum class RegisterServiceStatus {
        CREATED,
        PENDING_PAYMENT,
        PENDING_EXECUTION,
        COMPLETED,
    }
}