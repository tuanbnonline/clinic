package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServiceGroup}
 */
data class ServiceGroupDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var typeId: UUID? = null,
    var typeName: String? = null,
    var typeCode: String? = null,
    var sampleTypeId: UUID? = null,
    var sampleTypeName: String? = null,
    var sampleTypeCode: String? = null,

    val speciality: UUID? = null,
    val specialityName: String? = null,
    val resultPrintGroup: UUID? = null,
    val resultPrintGroupName: String? = null,
    val accountingReportGroup: UUID? = null,
    val accountingReportGroupName: String? = null,
    val clinicalReportGroup: UUID? = null,
    val clinicalReportGroupName: String? = null,
) : Serializable {
    constructor(
        sg: ServiceGroup,
        c: Category?,
        st: Category?,
        speciality: Category? = null,
        resultPrintGroup: Category? = null,
        accountingReportGroup: Category? = null,
        clinicalReportGroup: Category? = null,
    ) : this(
        id = sg.id,
        code = sg.code,
        name = sg.name,
        description = sg.description,
        isActive = sg.isActive,
        orderNum = sg.orderNum,
        typeId = sg.typeId,
        typeCode = c?.code,
        typeName = c?.name,
        sampleTypeId = sg.sampleTypeId,
        sampleTypeName = st?.name,
        sampleTypeCode = st?.code,
        speciality = speciality?.id,
        specialityName = speciality?.name,
        resultPrintGroup = resultPrintGroup?.id,
        resultPrintGroupName = resultPrintGroup?.name,
        accountingReportGroup = accountingReportGroup?.id,
        accountingReportGroupName = accountingReportGroup?.name,
        clinicalReportGroup = clinicalReportGroup?.id,
        clinicalReportGroupName = clinicalReportGroup?.name,
    )
}