package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Pharma
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.PharmaGroup}
 */
data class PharmaGroupDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: Long? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: Long? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0
) : Serializable {
    constructor(c: Pharma) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdatedBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        orderNum = c.orderNum,
    )
}