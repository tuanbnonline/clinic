package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Facility
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Facility}
 */
data class FacilityDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var vnCode: String? = null,
    var vnInsCode: String? = null,
    var specialityFacilityId: UUID? = null,
    var specialityFacilityName: String? = null,
    var typeFacilityId: UUID? = null,
    var typeFacilityName: String? = null,
    var groupFacilityId: UUID? = null,
    var groupFacilityName: String? = null,
    var areaId: UUID? = null,
    var areaName: String? = null,
    var provinceId: UUID? = null,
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
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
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