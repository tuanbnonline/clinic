package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import vn.vietlife.core.constant.Scope
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Service}
 */
data class ServiceDTO(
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
    var serviceClassId: UUID? = null,
    var unit: UUID? = null,
    var unitName: String? = null,
    var isLis: Boolean? = false,
    var isOutService: Boolean? = false,
    var isPacs: Boolean? = false,
    var onTheSpot: Boolean? = false,
    var testParameter: Boolean? = false,
    var typeProcedureSurgery: UUID? = null,
    var typeProcedureSurgeryName: String? = null,
    var timeProcess: Int? = null,
    var scope: Scope? = null,
    var serviceTypeId: UUID? = null,
    var serviceTypeName: String? = null,
    var serviceTypeCode: String? = null,
    var specialityName: String? = null,
    var maxQuantity: Int? = null,

    var separatePrint: Boolean? = false,
    var speciality: UUID? = null,
    var resultPrintGroup: String? = null,
    var resultPrintGroupName: String? = null,
    var accountingReportGroup: UUID? = null,
    var accountingReportGroupName: String? = null,
    var clinicalReportGroup: UUID? = null,
    var clinicalReportGroupName: String? = null,
) : Serializable {
    constructor(
        s: Service,
        serviceGroup: ServiceGroup?,
        unitName: String?,
        typeProcedureSurgeryName: String?,
        specialityName: String?,
    ) : this(
        id = s.id,
        code = s.code,
        name = s.name,
        description = s.description,
        isActive = s.isActive,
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
        serviceClassId = s.serviceClassId,
        unit = s.unit,
        unitName = unitName,
        isLis = s.isLis,
        onTheSpot = s.onTheSpot,
        isPacs = s.isPacs,
        testParameter = s.testParameter,
        typeProcedureSurgery = s.typeProcedureSurgery,
        typeProcedureSurgeryName = typeProcedureSurgeryName,
        timeProcess = s.timeProcess,
        scope = s.scope,
        maxQuantity = s.maxQuantity,
        separatePrint = s.separatePrint,
        specialityName = specialityName
    )

    constructor(
        s: Service,
        serviceGroup: ServiceGroup?,
        unitName: String?,
        typeProcedureSurgeryName: String?,
        specialityName: String?,
        serviceType: Category? = null,
    ) : this(s, serviceGroup, unitName, typeProcedureSurgeryName, specialityName) {
        serviceTypeId = serviceType?.id
        serviceTypeName = serviceType?.name
        serviceTypeCode = serviceType?.code
    }

    constructor(
        s: Service,
        serviceGroup: ServiceGroup?,
        unitName: String?,
        typeProcedureSurgeryName: String?,
        specialityName: String?,
        serviceType: Category? = null,
        accountingReportGroup: Category?,
        clinicalReportGroup: Category?,
    ) : this(
        s,
        serviceGroup,
        unitName,
        typeProcedureSurgeryName,
        specialityName,
        serviceType,
    ) {
        this.resultPrintGroup = s.resultPrintGroup
        this.resultPrintGroupName = s.resultPrintGroup
        this.accountingReportGroup = accountingReportGroup?.id
        this.accountingReportGroupName = accountingReportGroup?.name
        this.clinicalReportGroup = clinicalReportGroup?.id
        this.clinicalReportGroupName = clinicalReportGroup?.name
    }

}