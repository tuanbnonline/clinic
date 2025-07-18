package vn.vietlife.outpatientservice.business.register.dto.request

class PrescribedService(
    var siteId: Long? = null,
    var regNum: String? = null,
    var patientId: Long? = null,
    var registerId: Long? = null,
    var examId: Long? = null,
    var serviceTypeId: Long? = null,
    var serviceGroupId: Long? = null,
    var serviceId: Long? = null,
    var typePriceId: Long? = null,
    var price: Double? = null,
    var quantity: Int? = null,
    var cost: Double? = null,
    var isCombo: Boolean? = null,
    var comboId: Long? = null,
    var deptOrder: Long? = null,
    var userOrder: Long? = null,
    var areaId: Long? = null,
    var deptService: Long? = null,
    var userService: Long? = null,
    var feeId: Long? = null,
) {
}