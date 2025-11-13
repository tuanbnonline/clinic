package vn.vietlife.paraclinicalservice.lab.routine

import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import java.time.LocalDateTime
import java.util.*

class RoutineTestParameterRequest(
    val status: ServiceResultTestStatus,
    var serviceTestResults: List<RoutineServiceParameterTestResultProjection>
)

class RoutineTestResultRequest(
    var reportedBy: UUID? = null,
    var signedBy: UUID? = null,
    var practiceMethod: UUID? = null,
    var note: String? = null,
    var description: String? = null,
    var conclusion: String? = null,
    var serviceTestResults: List<RoutineServiceParameterTestResultProjection>? = null
)


class RoutineTestResultDetailResponse {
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
    var sampleTypeName: String? = null
    var attachments: List<RoutineTestResultAttachmentResponse> = listOf()
}

class RoutineTestResultAttachmentResponse {
    var fileName: String? = null
    var fileUrl: String? = null
}

open class RoutineTestResultResponse(
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var labAnalyzerId: UUID? = null,
    var labAnalyzerName: String? = null,
    var testParameter: Boolean? = null,
    var serviceParameters: List<RoutineServiceParameterTestResultProjection>? = null
)

class RoutineServiceParameterTestResultProjection(
    var parameterId: UUID? = null,
    var parameterCode: String? = null, //Ma Chi Tieu
    var parameterName: String? = null, //Ten chi tieu
    var testId: UUID? = null,
    var resultValue: String? = null, //Ket qua canh trái,phải, giữa dựa vào abnormalFlag
    var resultAt: LocalDateTime? = null,
    var referenceRange: String? = null, //Khoang tham chieu
    var unit: String? = null,//Don vi
    var status: String? = null,
    var typeData: String? = null, //    NUMERIC("Số"), //Định lượng
                                    //    TEXT("Ký tự"),//Định tính
    var abnormalFlag: String? = null, // Cờ bất thường: L,H,N; L-> LOW-> canh trái, H->HIGH -> canh phải, N->NORMAL -> Canh Giữa
) : RoutineTestResultResponse() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        other as RoutineServiceParameterTestResultProjection
        return serviceId == other.serviceId
    }

    override fun hashCode(): Int = serviceId.hashCode()
}
