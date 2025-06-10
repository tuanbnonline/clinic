package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.PharmaClass
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.PharmaClass}
 */
data class PharmaClassDTO(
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
    var orderNum: Int? = 0
) : Serializable {
    constructor(pharmaClass: PharmaClass) : this(
        createdAt = pharmaClass.createdAt,
        createdBy = pharmaClass.createdBy,
        lastUpdatedAt = pharmaClass.lastUpdatedAt,
        lastUpdateBy = pharmaClass.lastUpdatedBy,
        id = pharmaClass.id,
        code = pharmaClass.code,
        name = pharmaClass.name,
        description = pharmaClass.description,
        isActive = pharmaClass.isActive,
        isDeleted = pharmaClass.isDeleted,
        orderNum = pharmaClass.orderNum,
    )
}