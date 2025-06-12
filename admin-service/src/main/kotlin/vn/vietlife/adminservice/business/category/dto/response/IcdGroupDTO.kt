package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.IcdChapter
import vn.vietlife.adminservice.business.category.entity.IcdGroup
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.IcdGroup}
 */
data class IcdGroupDTO(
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
    var icdChapterId: Long? = null,
    var icdChapterName: String? = null,
    var nameEn: String? = null,
    var rangeIcd: String? = null
) : Serializable {
    constructor(c: IcdGroup, ic: IcdChapter?) : this(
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
        icdChapterId = c.icdChapterId,
        icdChapterName = ic?.name,
        nameEn = c.nameEn,
        rangeIcd = c.rangeIcd,

        )
}