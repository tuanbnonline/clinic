package vn.vietlife.lisservice.business.dto

import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.core.constant.lis.LisTypeData
import vn.vietlife.lisservice.business.entity.ReferenceRangeValue
import java.util.*

open class ServiceParameterAnalyzerRefRequest {
    var id: UUID? = null

    var labAnalyzerIds: List<UUID>? = listOf()

    var serviceId: UUID? = null

    var parameterId: UUID? = null

    var parameterCode: String? = null

    var parameterName: String? = null

    var unit: String? = null

    var typeData: LisTypeData? = null

    var splitData: Boolean? = null

    var generateValue: String? = null

    var generateRange: ReferenceRangeValue? = null

    var maleRange: ReferenceRangeValue? = null

    var femaleRange: ReferenceRangeValue? = null

    var childRange: ReferenceRangeValue? = null

    var description: String? = null

    var isActive: Boolean = false

    var orderNum: Int? = null

    var hostCode: String? = null

    var codeLis: String? = null
}

class ServiceParameterAnalyzerRefResponse : ServiceParameterAnalyzerRefRequest()

class PatientTestResultRequest {
    var age: Int? = null
    var sex: String? = null
    var labAnalyzerId: UUID? = null
    var testResults: List<ServiceParameterTestResultRequest>? = emptyList()
}

class ServiceParameterTestResultRequest {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var resultValue: String? = null
}

//open class ServiceParameterRequest {
//    var serviceId: UUID? = null
//    var parameterId: UUID? = null
//    var value: String? = null
//}

class ServiceParameterTestResultResponse {
    var serviceId: UUID? = null
    var parameterId: UUID? = null
    var resultValue: String? = null
    var unit: String? = null
    var typeData: LisTypeData? = null
    var referenceRange: String? = null
    var abnormalFlag: LisAbnormalFlag? = null
}

interface AnalyzerProjection {
    var id: UUID?
    var codeLis: String?
    var name: String?
}

interface ServiceParameterTypeDataProjection {
    val parameterId: UUID?
    var typeData: LisTypeData?
}

class ServiceAnalyzerRefPatientResponse {
    var parameterId: UUID? = null
    var parameterCode: String? = null
    var serviceId: UUID? = null
    var unit: String? = null
    var typeData: LisTypeData? = null
    var referenceRange: String? = null
}

class ParameterHostCodeRequest {
    var serviceAnalyzerRefId: UUID? = null
    var hostCode: String? = null
}

interface ParameterHostCodeProjection {
    var serviceAnalyzerRefId: UUID?
    var parameterId: UUID?
    var parameterName: String?
    var parameterCode: String?
    var hostCode: String?
}