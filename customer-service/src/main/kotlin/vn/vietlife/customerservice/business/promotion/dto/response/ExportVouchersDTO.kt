package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.utils.mapper.*
import java.util.UUID

data class ExportVouchersDTO(

    var index: Int? = 0,

    @ExcelColumn("id")
    var id: UUID? = null,

    @ExcelColumn("typeName")
    var typeName: String? = null,

    @ExcelColumn("code")
    var code: String? = null,

    @ExcelColumn("name")
    var name: String? = null,

)
