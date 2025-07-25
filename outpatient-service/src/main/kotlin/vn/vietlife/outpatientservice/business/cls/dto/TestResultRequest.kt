package vn.vietlife.outpatientservice.business.cls.dto

class TestResultRequest(
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var note: String? = null,
    var description: String? = null,
    var conclusion: String? = null,
    var serviceTestResults: List<ServiceTestResultRequest>? = null
)

class ServiceTestResultRequest(
    val testId: Int? = null,
    val serviceId: String? = null,
    val parameterId: String? = null,
    val resultValue: String? = null,
    val labAnalyzerId: Long? = null
)