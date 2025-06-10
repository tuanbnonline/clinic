package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Icd
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Icd}
 */
data class IcdDTO(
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
    var icdGroupId: Long? = null,
    var icdGroupCode: String? = null,
    var icdGroupName: String? = null,
    var nameEn: String? = null,
    var parentId: Long? = null,
) : Serializable {
    constructor(c: Icd, icdGroupName: String?, icdGroupCode: String?) : this(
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
        icdGroupId = c.icdGroupId,
        icdGroupCode = icdGroupCode,
        icdGroupName = icdGroupName,
        nameEn = c.nameEn,
        parentId = c.parentId,
    )
}