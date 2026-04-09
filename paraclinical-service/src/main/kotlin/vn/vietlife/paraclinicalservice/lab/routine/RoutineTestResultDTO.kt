package vn.vietlife.paraclinicalservice.lab.routine

import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeData
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultHeaderResponse
import java.time.LocalDateTime
import java.util.*

class RoutineTestResultRequest(
    val status: ServiceResultTestStatus? = null,
    var labAnalyzerId: UUID? = null,
    var note: String? = null,
    var testResults: List<RoutineTestResultProjection>? = listOf()
) : ResultHeaderRequest()

class RoutineResultHeaderResponse : ResultHeaderResponse() {
    var note: String? = null
    var labAnalyzerId: UUID? = null
}

class RoutineTestResultProjection(
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var labAnalyzerId: UUID? = null,
    var labAnalyzerCode: String? = null,
    var labAnalyzerName: String? = null,
    var testParameter: Boolean? = null,
    var parameterId: UUID? = null,
    var parameterCode: String? = null, //Ma Chi Tieu
    var parameterName: String? = null, //Ten chi tieu
    var testId: UUID? = null,
    var resultValue: String? = null, //Ket qua canh trái,phải, giữa dựa vào abnormalFlag
    var resultAt: LocalDateTime? = null,
    var referenceRange: String? = null, //Khoang tham chieu
    var unit: String? = null,//Don vi
    var status: ServiceResultTestStatus? = null,
    var typeData: LisTypeData? = null, //    NUMERIC("Số"), //Định lượng    ,    TEXT("Ký tự"),//Định tính
    var abnormalFlag: LisAbnormalFlag? = null, // Cờ bất thường: L,H,N; L-> LOW-> canh trái, H->HIGH -> canh phải, N->NORMAL -> Canh Giữa
    var orderNum: Int? = null,
    var specimenTestId: UUID? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        other as RoutineTestResultProjection
        return serviceId == other.serviceId
    }

    override fun hashCode(): Int = serviceId.hashCode()
}
