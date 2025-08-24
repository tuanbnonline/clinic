package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ExamReason
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ExamReason}
 */
data class ExamReasonCategoryDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var orderNum: Int? = 0,
) : Serializable {
    constructor(er: ExamReason) : this(
        id = er.id,
        code = er.code,
        name = er.name,
        orderNum = er.orderNum,
    )
}