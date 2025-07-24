package vn.vietlife.outpatientservice.business.cls.dto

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
    var status: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,
    var serviceTestResults: List<ServiceTestResultResponse>? = null
)

open class TestResultResponse(
    var testId: Long? = null,
    var sid: String? = null,
    var serviceGroupId: Long? = null,
    var serviceGroupCode: String? = null,
    var serviceGroupName: String? = null,
    var resultValue: String? = null,
    var resultAt: LocalDateTime? = null,
    var referenceRage: String? = null,
    var unit: String? = null,
    var status: String? = null,
    var labAnalyzerCode: String? = null,
    var typeData: String? = null,
    var abnormalFlag: String? = null,
)

class ServiceTestResultResponse(
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var hasParameter: Boolean? = null,
    var serviceParameters: List<ServiceParameterTestResultResponse>? = null
) : TestResultResponse() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        other as ServiceTestResultResponse
        return serviceId == other.serviceId
    }

    override fun hashCode(): Int = serviceId.hashCode()
}

class ServiceParameterTestResultResponse(
    var parameterId: Long? = null,
    var parameterCode: String? = null,
    var parameterName: String? = null,
) : TestResultResponse()


interface ServiceParameterTestResultProjection {
    var testId: Long?
    var sid: String?
    var serviceId: Long?
    var serviceCode: String?
    var serviceName: String?
    var hasParameter: Boolean?
    var serviceGroupId: Long?
    var serviceGroupCode: String?
    var serviceGroupName: String?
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
