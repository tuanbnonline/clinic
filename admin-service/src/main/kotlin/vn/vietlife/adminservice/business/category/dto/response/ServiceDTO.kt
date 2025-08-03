package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Scope
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Service}
 */
data class ServiceDTO(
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
    var onTheSpot: Boolean? = false,
    var testParameter: Boolean? = false,
    var typeProcedureSurgery: Long? = null,
    var typeProcedureSurgeryName: String? = null,
    var timeProcess: Int? = null,
    var scope: Scope? = null,
    var serviceTypeId: Long? = null,
    var serviceTypeName: String? = null,
    var serviceTypeCode: String? = null,
) : Serializable {
    constructor(s: Service, serviceGroup: ServiceGroup?, unitName: String?, typeProcedureSurgeryName: String?) : this(
        createdAt = s.createdAt,
        createdBy = s.createdBy,
        lastUpdatedAt = s.lastUpdatedAt,
        lastUpdatedBy = s.lastUpdatedBy,
        id = s.id,
        code = s.code,
        name = s.name,
        description = s.description,
        isActive = s.isActive,
        isDeleted = s.isDeleted,
        orderNum = s.orderNum,
        codeAccounting = s.codeAccounting,
        codeMoh = s.codeMoh,
        codeVnIns = s.codeVnIns,
        codeVnInsPrice = s.codeVnInsPrice,
        shortName = s.shortName,
        vnInsName = s.vnInsName,
        serviceGroupId = s.serviceGroupId,
        serviceGroupName = serviceGroup?.name,
        serviceGroupCode = serviceGroup?.code,
        unit = s.unit,
        unitName = unitName,
        isLis = s.isLis,
        onTheSpot = s.onTheSpot,
        testParameter = s.testParameter,
        typeProcedureSurgery = s.typeProcedureSurgery,
        typeProcedureSurgeryName = typeProcedureSurgeryName,
        timeProcess = s.timeProcess,
        scope = s.scope,
    ) {

    }

    constructor(
        s: Service,
        serviceGroup: ServiceGroup?,
        unitName: String?,
        typeProcedureSurgeryName: String?,
        serviceType: Category? = null,
    ) : this(s, serviceGroup, unitName, typeProcedureSurgeryName) {
        serviceTypeId = serviceType?.id
        serviceTypeName = serviceType?.name
        serviceTypeCode = serviceType?.code
    }
}