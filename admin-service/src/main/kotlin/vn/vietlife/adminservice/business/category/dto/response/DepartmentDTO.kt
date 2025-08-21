package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Department
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Department}
 */
data class DepartmentDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var blockId: UUID? = null,
    var blockName: String? = null,
    var typeId: UUID? = null,
    var typeName: String? = null,
    var nameEn: String? = null,
    var nameShort: String? = null,
    var parentId: UUID? = null,
    var parentName: String? = null,
    var path: String? = null,
    var managerId: UUID? = null,
    var managerName: String? = null,
    var status: Department.Status? = null
) : Serializable {
    constructor(
        c: Department,
        siteName: String?,
        blockName: String?,
        typeName: String?,
        parentName: String?,
        managerName: String?
    ) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        siteId = c.siteId,
        siteName = siteName,
        blockId = c.blockId,
        blockName = blockName,
        typeId = c.typeId,
        typeName = typeName,
        nameEn = c.nameEn,
        nameShort = c.nameShort,
        parentId = c.parentId,
        parentName = parentName,
        path = c.path,
        managerId = c.managerId,
        managerName = managerName,
        status = c.status,
    )
}