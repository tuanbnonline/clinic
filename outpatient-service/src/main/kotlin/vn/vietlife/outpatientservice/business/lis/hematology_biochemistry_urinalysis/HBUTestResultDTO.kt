package vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis

import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import java.time.LocalDateTime

class HBUTestParameterRequest(
    val testIds: List<Long>,
    val status: ServiceResultTestStatus
)

class HBUTestResultRequest(
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
    var note: String? = null,
    var description: String? = null,
    var conclusion: String? = null,
    var HBUServiceTestResults: List<HBUServiceHBUTestResult>? = null
)


class BHUTestResultResponse(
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
    var HBUServiceTestResults: List<HBUServiceHBUTestResult>? = null
)

open class HBUTestResult(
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
    var labAnalyzerId: Long? = null,
    var labAnalyzerCode: String? = null,
    var labAnalyzerName: String? = null,
    var typeData: String? = null,
    var abnormalFlag: String? = null,
)

class HBUServiceHBUTestResult(
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var testParameter: Boolean? = null,
    var serviceParameters: List<HBUServiceParameterTestResult>? = null
) : HBUTestResult() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        other as HBUServiceHBUTestResult
        return serviceId == other.serviceId
    }

    override fun hashCode(): Int = serviceId.hashCode()
}

class HBUServiceParameterTestResult(
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var parameterId: Long? = null,
    var parameterCode: String? = null,
    var parameterName: String? = null,
) : HBUTestResult()


interface ServiceParameterTestResultProjection {
    var testId: Long?
    var sid: String?
    var serviceId: Long?
    var serviceCode: String?
    var serviceName: String?
    var testParameter: Boolean?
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
    var labAnalyzerId: Long?
    var labAnalyzerCode: String?
    var labAnalyzerName: String?
    var typeData: String?
    var abnormalFlag: String
}