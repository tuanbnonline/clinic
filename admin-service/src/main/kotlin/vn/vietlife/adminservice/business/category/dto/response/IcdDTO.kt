package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Icd
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Icd}
 */
data class IcdDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var icdGroupId: UUID? = null,
    var icdGroupCode: String? = null,
    var icdGroupName: String? = null,
    var nameEn: String? = null,
    var parentId: UUID? = null,
) : Serializable {
    constructor(c: Icd, icdGroupName: String?, icdGroupCode: String?) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        icdGroupId = c.icdGroupId,
        icdGroupCode = icdGroupCode,
        icdGroupName = icdGroupName,
        nameEn = c.nameEn,
        parentId = c.parentId,
    )
}