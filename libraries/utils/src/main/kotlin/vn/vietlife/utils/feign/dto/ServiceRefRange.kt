package vn.vietlife.utils.feign.dto

import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeData
import java.util.UUID


class PatientTestResultFeignRequest {
    var age: Int? = null
    var sex: String? = null
    var labAnalyzerId: UUID? = null
    var testResults: List<AbnormalFlagTestResultRequest>? = emptyList()
}

open class AbnormalFlagTestResultRequest {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var resultValue: String? = null
}

class AbnormalFlagTestResultFeignResponse {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var value: String? = null
    var unit: String? = null
    var typeData: LisTypeData? = null
    var referenceRange: String? = null
    var abnormalFlag: LisAbnormalFlag? = null
}

class ServiceAnalyzerRefPatientResponse {
    var parameterId: UUID? = null
    var parameterCode: String? = null
    var parameterName: String? = null
    var serviceId: UUID? = null
    var unit: String? = null
    var typeData: LisTypeData? = null
    var referenceRange: String? = null
    var orderNum: Int? = null
}