package vn.vietlife.outpatientservice.business.register.dto.request

class PrescribedService(
    var siteId: Long? = null,
    var regNum: String = "",
    var patientId: Long = 0,
    var registerId: Long = 0,
    var examId: Long = 0,
    var serviceTypeId: Long = 0,
    var serviceGroupId: Long? = null,
    var serviceGroupCode: String? = null,
    var serviceId: Long = 0,
    var typePriceId: Long = 0,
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