package vn.vietlife.reportservice.paraclinical.dto.serviceresult

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

//Routine Xet Nghiem Thuong Quy-> Mien Dich, Sinh Hoa, Huyet Hoc, Nuoc Tieu, Di Nguyen
open class RoutineServiceTestResult(
    var serviceId: String? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceGroupId: String? = null,
    var serviceGroupCode: String? = null,
    var serviceGroupName: String? = null,
    var labAnalyzerId: String? = null,
    var labAnalyzerCode: String? = null,
    var labAnalyzerName: String? = null,
    var testParameter: Boolean? = null,
    var serviceParameters: List<RoutineServiceParameterTestResultProjection>? = null
)

class RoutineServiceParameterTestResultProjection(
    var parameterId: String? = null,
    var parameterCode: String? = null, //Ma Chi Tieu
    var parameterName: String? = null, //Ten chi tieu
    var testId: String? = null,
    var resultValue: String? = null, //Ket qua canh trái,phải, giữa dựa vào abnormalFlag
//    var resultAt: LocalDateTime? = null,
    var referenceRange: String? = null, //Khoang tham chieu
    var unit: String? = null,//Don vi
    var status: String? = null,
    var typeData: String? = null, //    NUMERIC("Số"), //Định lượng
    //    TEXT("Ký tự"),//Định tính
    var abnormalFlag: String? = null, // Cờ bất thường: L,H,N; L-> LOW-> canh trái, H->HIGH -> canh phải, N->NORMAL -> Canh Giữa
    var orderNum: Int? = null,
) : RoutineServiceTestResult() {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        other as RoutineServiceParameterTestResultProjection
        return serviceId == other.serviceId
    }

    override fun hashCode(): Int = serviceId.hashCode()
}

class RoutineTestResult {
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
    var diagnosis: String? = null //chuan doan
    var registerCode: String? = null //ma ho so

    var userOrderName: String? = null //bs chi dinh
    var orderAt: LocalDateTime? = null //thoi gian chi dinh
    var registerOrderNumber: String? = null //so phieu chi dinh

    var collectedByName: String? = null //nguoi lay mau
    var collectedAt: LocalDateTime? = null
    var sampleStatus: String? = null

    var receivedByName: String? = null //nguoi nhan mau
    var receivedAt: LocalDateTime? = null //thoi gian nhan mau

    var confirmedAt: LocalDateTime? = null //thoi gian xac nhan

    var reportedByName: String? = null //Ki Thuat Vien

    var signedByName: String? = null //Bac si xet nghiem
    var signedAt: LocalDateTime? = null //thoi gian tra kq

    var serviceParameters: List<RoutineServiceTestResult>? = null
}