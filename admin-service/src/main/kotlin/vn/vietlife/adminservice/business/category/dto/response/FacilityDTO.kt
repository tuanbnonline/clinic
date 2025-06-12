package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Facility
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Facility}
 */
data class FacilityDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var vnCode: String? = null,
    var vnInsCode: String? = null,
    var specialityFacilityId: Long? = null,
    var specialityFacilityName: String? = null,
    var typeFacilityId: Long? = null,
    var typeFacilityName: String? = null,
    var groupFacilityId: Long? = null,
    var groupFacilityName: String? = null,
    var areaId: Long? = null,
    var areaName: String? = null,
    var provinceId: Long? = null,
    var provinceName: String? = null,
    var fullAddress: String? = null
) : Serializable {
    constructor(
        c: Facility,
        specialityFacilityName: String?,
        typeFacilityName: String?,
        groupFacilityName: String?,
        areaName: String?,
        provinceName: String?
    ) : this(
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
        vnCode = c.vnCode,
        vnInsCode = c.vnInsCode,
        specialityFacilityId = c.specialityFacilityId,
        specialityFacilityName = specialityFacilityName,
        typeFacilityId = c.typeFacilityId,
        typeFacilityName = typeFacilityName,
        groupFacilityId = c.groupFacilityId,
        groupFacilityName = groupFacilityName,
        areaId = c.areaId,
        areaName = areaName,
        provinceId = c.provinceId,
        provinceName = provinceName,
        fullAddress = c.fullAddress,
    )
}