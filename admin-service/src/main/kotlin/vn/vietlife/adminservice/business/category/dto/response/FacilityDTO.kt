package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Facility}
 */
data class FacilityDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
    var orderNum: Int? = 0,
    var vnCode: String? = null,
    var vnInsCode: String? = null,
    var specialityFacilityId: Long? = null,
    var specialityFacilityName: String? = null,
    var typeFacilityId: Long? = null,
    var typeFacilityName: Long? = null,
    var groupFacilityId: Long? = null,
    var groupFacilityName: String? = null,
    var areaId: Long? = null,
    var areaName: String? = null,
    var provinceId: Long? = null,
    var provinceName: String? = null,
    var fullAddress: String? = null
) : Serializable