package vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis

import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class HBUTestParameterRequest(
    val status: ServiceResultTestStatus,
    var serviceTestResults: List<HBUServiceParameterTestResultProjection>
)

class HBUTestResultRequest(
    var reportedBy: UUID? = null,
    var signedBy: UUID? = null,
    var practiceMethod: UUID? = null,
    var note: String? = null,
    var description: String? = null,
    var conclusion: String? = null,
    var serviceTestResults: List<HBUServiceParameterTestResultProjection>? = null
)


class HBUTestResultDetailResponse {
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

open class HBUTestResultResponse(
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var labAnalyzerId: UUID? = null,
    var labAnalyzerName: String? = null,
    var testParameter: Boolean? = null,
    var serviceParameters: List<HBUServiceParameterTestResultProjection>? = null
)

class HBUServiceParameterTestResultProjection(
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
) : HBUTestResultResponse() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        other as HBUServiceParameterTestResultProjection
        return serviceId == other.serviceId
    }

    override fun hashCode(): Int = serviceId.hashCode()
}


class HBUPrintTestResultResponse {
    var siteName: String? = null //co so kham chua benh
    var siteAddress: String? = null
    var sitePhone: String? = null
    var website: String? = null
    var siteEmail: String? = null

    var resultHeaderId: UUID? = null
    var resultHeaderCode: String? = null
    var pid: String? = null //ma khach hang
    var patientName: String? = null //ho ten benh nhan
    var dateOfBirth: LocalDate? = null
    var gender: String? = null
    var address: String? = null
    var preliminaryDiagnosis: String? = null //chuan doan
    var registerCode: String? = null //ma ho so

    var userOrder: UUID? = null //bs chi dinh
    var orderAt: LocalDateTime? = null //thoi gian chi dinh
    var registerOrderNumber: String? = null //so phieu chi dinh

    var collectedBy: UUID? = null //nguoi lay mau
    var collectedAt: LocalDateTime? = null
    var sampleStatus: String? = null

    var receivedBy: UUID? = null //nguoi nhan mau
    var receivedAt: LocalDateTime? = null

    var confirmedAt: LocalDateTime? = null //thoi gian xac nhan
    var signedAt: LocalDateTime? = null //thoi gian tra kq

    var reportedBy: UUID? = null //Ki Thuat Vien
    var signedBy: UUID? = null //Bac si xet nghiem

    var serviceParameters: List<HBUTestResultResponse>? = null
}