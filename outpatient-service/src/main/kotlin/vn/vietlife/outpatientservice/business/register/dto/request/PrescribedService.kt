package vn.vietlife.outpatientservice.business.register.dto.request

import java.util.*

class PrescribedService(
    var siteId: UUID? = null,
    var regNum: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var examId: UUID? = null,
    var registerOrderId: UUID? = null,
    var serviceTypeId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    var typePriceId: UUID? = null,
    var price: Double? = null,
    var quantity: Int? = null,
    var cost: Double? = null,
    var isCombo: Boolean? = null,
    var comboId: UUID? = null,
    var deptOrder: UUID? = null,
    var userOrder: UUID? = null,
    var areaId: UUID? = null,
    var deptService: UUID? = null,
    var userService: UUID? = null,
    var feeId: UUID? = null,
) {
}