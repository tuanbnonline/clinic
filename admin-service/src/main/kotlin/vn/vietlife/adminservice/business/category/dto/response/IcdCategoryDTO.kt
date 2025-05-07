package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Icd
import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Icd}
 */
data class IcdCategoryDTO(
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var orderNum: Int? = 0,
    var parentId: Long? = null,
) : Serializable {
}