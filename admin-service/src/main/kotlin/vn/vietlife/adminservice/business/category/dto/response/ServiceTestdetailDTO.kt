package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ServiceTestdetail
import vn.vietlife.adminservice.business.category.entity.TypeData
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServiceTestdetail}
 */
data class ServiceTestdetailDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
    var orderNum: Int? = 0,
    var serviceId: Long? = null,
    var serviceName: String? = null,
    var parameterId: Long? = null,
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
    constructor(c: ServiceTestdetail, serviceName: String?) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdateBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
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