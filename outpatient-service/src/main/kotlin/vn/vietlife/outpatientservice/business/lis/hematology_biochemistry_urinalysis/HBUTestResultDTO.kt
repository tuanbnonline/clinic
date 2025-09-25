package vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis

import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import java.time.LocalDateTime
import java.util.*

class HBUTestParameterRequest(
    val status: ServiceResultTestStatus,
    var serviceTestResults: List<HBUServiceParameterTestResult>
)

class HBUTestResultRequest(
    var reportedBy: UUID? = null,
    var signedBy: UUID? = null,
    var practiceMethod: UUID? = null,
    var note: String? = null,
    var description: String? = null,
    var conclusion: String? = null,
    var serviceTestResults: List<HBUServiceParameterTestResult>? = null
)


class BHUTestResultResponse {
    var resultHeaderId: UUID? = null
    var registerOrderNumber: String? = null
    var reportedBy: UUID? = null
    var signedBy: UUID? = null
    var deptService: UUID? = null
    var practiceMethod: UUID? = null
    var note: String? = null
    var description: String? = null
    var conclusion: String? = null
    var status: String? = null
    var collectedAt: LocalDateTime? = null
    var signedAt: LocalDateTime? = null
    var attachments: List<HBUTestResultAttachmentResponse> = listOf()
}

class HBUTestResultAttachmentResponse {
    var fileName: String? = null
    var fileUrl: String? = null
}

open class HBUTestResult(
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var labAnalyzerId: UUID? = null,
    var testParameter: Boolean? = null,
    var serviceParameters: List<HBUServiceParameterTestResult>? = null
)

class HBUServiceParameterTestResult(
    var parameterId: UUID? = null,
    var parameterCode: String? = null,
    var parameterName: String? = null,
    var testId: UUID? = null,
    var resultValue: String? = null,
    var resultAt: LocalDateTime? = null,
    var referenceRange: String? = null,
    var unit: String? = null,
    var status: String? = null,
    var typeData: String? = null,
    var abnormalFlag: String? = null,
) : HBUTestResult() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        other as HBUServiceParameterTestResult
        return serviceId == other.serviceId
    }

    override fun hashCode(): Int = serviceId.hashCode()
}

class ServiceParameterTestResult {
    var testId: UUID? = null
    var serviceId: UUID? = null
    var serviceCode: String? = null
    var serviceName: String? = null
    var testParameter: Boolean? = null
    var parameterId: UUID? = null
    var parameterCode: String? = null
    var parameterName: String? = null
    var resultValue: String? = null
    var resultAt: LocalDateTime? = null
    var referenceRange: String? = null
    var unit: String? = null
    var status: String? = null
    var labAnalyzerId: UUID? = null
    var typeData: String? = null
    var abnormalFlag: String? = null
}