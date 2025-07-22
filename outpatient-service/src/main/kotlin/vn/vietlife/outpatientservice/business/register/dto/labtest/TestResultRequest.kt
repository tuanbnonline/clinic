package vn.vietlife.outpatientservice.business.register.dto.labtest

class TestResultRequest(
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var note: String? = null,
    var description: String? = null,
    var serviceTestResult: List<ServiceTestResultRequest>? = null
)