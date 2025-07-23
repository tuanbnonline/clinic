package vn.vietlife.outpatientservice.business.register.dto.labtest

import java.time.LocalDateTime

class TestResultDetailResponse(
    var registerOrderNumber: String? = null,
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var note: String? = null,
    var description: String? = null,
    var conclusion: String? = null,
    var serviceTestResults: List<ServiceTestResultResponse>? = null
)


class ServiceTestResultResponse(
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceParameters: List<ServiceParameterTestResultResponse>? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        other as ServiceTestResultResponse
        return serviceId == other.serviceId
    }

    override fun hashCode(): Int = serviceId.hashCode()
}

interface ServiceParameterTestResultResponse {
    var testId: Long?
    var sid: String?
    var serviceId: Long?
    var serviceCode: String?
    var serviceName: String?
    var parameterId: Long?
    var parameterCode: String?
    var parameterName: String?
    var resultValue: String?
    var resultAt: LocalDateTime?
    var referenceRage: String?
    var unit: String?
    var status: String?
    var labAnalyzerCode: String?
    var typeData: String?
    var abnormalFlag: String
}
