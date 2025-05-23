package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ServiceTestdetail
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
    var parameterCode: String? = null,
    var unit: String? = null,
    var maleMinValue: Double? = null,
    var maleMaxValue: Double? = null,
    var femaleMinValue: Double? = null,
    var femaleMaxValue: Double? = null,
    var childMinValue: Double? = null,
    var childMaxValue: Double? = null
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
        parameterCode = c.parameterCode,
        unit = c.unit,
        maleMinValue = c.maleMinValue,
        maleMaxValue = c.maleMaxValue,
        femaleMinValue = c.femaleMinValue,
        femaleMaxValue = c.femaleMaxValue,
        childMinValue = c.childMinValue,
        childMaxValue = c.childMaxValue,
        serviceName = serviceName,
    )
}