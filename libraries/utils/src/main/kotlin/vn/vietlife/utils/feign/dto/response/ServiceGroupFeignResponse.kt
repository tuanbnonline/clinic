package vn.vietlife.utils.feign.dto.response

import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Category}
 */
data class ServiceGroupFeignResponse(
    var id: UUID? = null,
    var code: String? = null,
    var typeId: UUID? = null,
    var typeCode: String? = null,
    var name: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,

    ) : Serializable