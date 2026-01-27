package vn.vietlife.utils.feign.dto.response

import java.io.Serializable
import java.util.*

data class ServiceFeignResponse(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var codeAccounting: String? = null,
    var codeMoh: String? = null,
    var codeVnIns: String? = null,
    var codeVnInsPrice: String? = null,
    var shortName: String? = null,
    var vnInsName: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupName: String? = null,
    var serviceGroupCode: String? = null,
    var unit: UUID? = null,
    var unitName: String? = null,
    var isLis: Boolean? = false,
    var isOutService: Boolean? = false,
    var isPacs: Boolean? = false,
    var separatePrint: Boolean? = true,
    var onTheSpot: Boolean? = null,
    var testParameter: Boolean? = false,
    var typeProcedureSurgery: UUID? = null,
    var typeProcedureSurgeryName: String? = null,
    var timeProcess: Int? = null,
    var scope: Scope? = null,
    var serviceTypeId: UUID? = null,
    var serviceTypeName: String? = null,
    var serviceTypeCode: String? = null,
) : Serializable {
    enum class Scope {
        OUTPATIENT,         // Ngoại trú
        INPATIENT,          // Nội trú
        BOTH_IN_AND_OUT     // Cả nội trú và ngoại trú
    }
}