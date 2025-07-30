package vn.vietlife.outpatientservice.business.cls.hematology_biochemistry_urinalysis

class HBUTestResultRequest(
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var note: String? = null,
    var description: String? = null,
    var conclusion: String? = null,
    var serviceTestResults: List<ServiceTestResult>? = null
)