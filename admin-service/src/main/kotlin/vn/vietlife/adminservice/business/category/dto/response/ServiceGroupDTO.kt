package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServiceGroup}
 */
data class ServiceGroupDTO(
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
    var orderNum: Int? = 0,
    var typeId: Long? = null,
    var typeName: String? = null,
    var typeCode: String? = null
) : Serializable {
    constructor(sg: ServiceGroup, c: Category?) : this(
        createdAt = sg.createdAt,
        createdBy = sg.createdBy,
        lastUpdatedAt = sg.lastUpdatedAt,
        lastUpdatedBy = sg.lastUpdatedBy,
        id = sg.id,
        code = sg.code,
        name = sg.name,
        description = sg.description,
        isActive = sg.isActive,
        isDeleted = sg.isDeleted,
        orderNum = sg.orderNum,
        typeId = sg.typeId,
        typeCode = c?.code,
        typeName = c?.name,
    ) {

    }
}