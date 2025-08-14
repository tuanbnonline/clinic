package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ServiceRefRange
import vn.vietlife.adminservice.business.category.entity.TypeData
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServiceRefRange}
 */
data class ServiceRefRangeDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var serviceId: UUID? = null,
    var serviceName: String? = null,
    var parameterId: UUID? = null,
    var maleMinValue: Double? = null,
    var maleMaxValue: Double? = null,
    var femaleMinValue: Double? = null,
    var femaleMaxValue: Double? = null,
    var childMinValue: Double? = null,
    var childMaxValue: Double? = null,
    var typeData: TypeData? = null,
    var splitData: Boolean? = null,
    var generateValue: String? = null,
    var generateValueMin: Double? = null,
    var generateValueMax: Double? = null,
) : Serializable {
    constructor(c: ServiceRefRange, serviceName: String?) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        serviceId = c.serviceId,
        parameterId = c.parameterId,
        maleMinValue = c.maleMinValue,
        maleMaxValue = c.maleMaxValue,
        femaleMinValue = c.femaleMinValue,
        femaleMaxValue = c.femaleMaxValue,
        childMinValue = c.childMinValue,
        childMaxValue = c.childMaxValue,
        serviceName = serviceName,
        typeData = c.typeData,
        splitData = c.splitData,
        generateValue = c.generateValue,
        generateValueMin = c.generateValueMin,
        generateValueMax = c.generateValueMax,
    )
}