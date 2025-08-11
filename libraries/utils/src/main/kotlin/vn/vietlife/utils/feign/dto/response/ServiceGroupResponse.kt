package vn.vietlife.utils.feign.dto.response

import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Category}
 */
data class ServiceGroupResponse(
    var createdAt: LocalDateTime? = null,
    var createdBy: Long? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: Long? = null,
    var id: Long? = null,
    var code: String? = null,
    var typeId: String? = null,
    var typeCode: String? = null,
    var name: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,

    ) : Serializable