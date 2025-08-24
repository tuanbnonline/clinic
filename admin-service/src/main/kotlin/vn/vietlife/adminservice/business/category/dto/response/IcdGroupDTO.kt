package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.IcdChapter
import vn.vietlife.adminservice.business.category.entity.IcdGroup
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.IcdGroup}
 */
data class IcdGroupDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var icdChapterId: UUID? = null,
    var icdChapterName: String? = null,
    var nameEn: String? = null,
    var rangeIcd: String? = null
) : Serializable {
    constructor(c: IcdGroup, ic: IcdChapter?) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        icdChapterId = c.icdChapterId,
        icdChapterName = ic?.name,
        nameEn = c.nameEn,
        rangeIcd = c.rangeIcd,

        )
}