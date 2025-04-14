package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Site}
 */
data class SiteDTO(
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
    var siteTypeId: Long? = null,
    var siteTypeName: String? = null,
    var areaId: Long? = null,
    var areaName: String? = null,
    var fullName: String? = null,
    var documentName: String? = null,
    var fullAdd: String? = null,
    var email: String? = null,
    var faxNumber: String? = null,
    var phoneNumber: String? = null
) : Serializable