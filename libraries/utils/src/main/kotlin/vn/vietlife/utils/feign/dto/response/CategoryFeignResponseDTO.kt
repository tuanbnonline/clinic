package vn.vietlife.utils.feign.dto.response

import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Category}
 */
data class CategoryFeignResponseDTO(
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
    var groupId: Long? = null,
    var groupCode: String? = null,
    var isDefault: Boolean = false,
    var parentId: Long? = null
) : Serializable