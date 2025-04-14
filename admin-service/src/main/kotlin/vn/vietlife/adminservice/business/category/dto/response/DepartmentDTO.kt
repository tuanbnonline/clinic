package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Department
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Department}
 */
data class DepartmentDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
    var orderNum: Int? = 0,
    var siteId: Long? = null,
    var siteName: String? = null,
    var blockId: Long? = null,
    var blockName: String? = null,
    var typeId: Long? = null,
    var typeName: Long? = null,
    var nameEn: String? = null,
    var nameShort: String? = null,
    var parentId: Long? = null,
    var parentName: Long? = null,
    var path: String? = null,
    var managerId: Long? = null,
    var managerName: String? = null,
    var status: Department.Status? = null
) : Serializable