package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.IcdChapter
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.IcdChapter}
 */
data class IcdChapterDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var nameEn: String? = null,
    var rangeIcdGroup: String? = null
) : Serializable {
    constructor(c: IcdChapter) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        nameEn = c.nameEn,
        rangeIcdGroup = c.rangeIcdGroup,
    )
}