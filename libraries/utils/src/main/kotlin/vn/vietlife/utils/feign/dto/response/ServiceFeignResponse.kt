package vn.vietlife.utils.feign.dto.response

import java.io.Serializable
import java.time.LocalDateTime

data class ServiceFeignResponse(
    var createdAt: LocalDateTime? = null,
    var createdBy: Long? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: Long? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var codeAccounting: String? = null,
    var codeMoh: String? = null,
    var codeVnIns: String? = null,
    var codeVnInsPrice: String? = null,
    var shortName: String? = null,
    var vnInsName: String? = null,
    var serviceGroupId: Long? = null,
    var serviceGroupName: String? = null,
    var serviceGroupCode: String? = null,
    var unit: Long? = null,
    var unitName: String? = null,
    var isLis: Boolean? = false,
    var isOutService: Boolean? = false,
    var onTheSpot: Boolean? = null,
    var testParameter: Boolean? = false,
    var typeProcedureSurgery: Long? = null,
    var typeProcedureSurgeryName: String? = null,
    var timeProcess: Int? = null,
    var scope: Scope? = null,
    var serviceTypeId: Long? = null,
    var serviceTypeName: String? = null,
    var serviceTypeCode: String? = null,
) : Serializable {
    enum class Scope {
        OUTPATIENT,         // Ngoại trú
        INPATIENT,          // Nội trú
        BOTH_IN_AND_OUT     // Cả nội trú và ngoại trú
    }
}