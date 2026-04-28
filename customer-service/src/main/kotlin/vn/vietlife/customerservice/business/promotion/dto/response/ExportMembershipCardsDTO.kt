package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.core.constant.customer.MembershipCardStatus
import vn.vietlife.utils.mapper.BooleanLabel
import vn.vietlife.utils.mapper.EnumLabel
import vn.vietlife.utils.mapper.ExcelColumn
import vn.vietlife.utils.mapper.FormatNumber
import java.util.UUID

data class ExportMembershipCardsDTO(

    var index: Int? = 0,

    @ExcelColumn("id")
    var id: UUID? = null,

    @ExcelColumn("typeName")
    var typeName: String? = null,

    @ExcelColumn("name")
    var name: String? = null,

    @ExcelColumn("code")
    var code: String? = null,

    @ExcelColumn("min_revenue")
    @FormatNumber
    var minRevenueString: String? = null,

    @ExcelColumn("min_visit")
    var minVisit: Int? = null,

    @ExcelColumn("discount_percent")
    var discountPercent: Double? = null,

    @ExcelColumn("duration")
    var duration: Int? = null,

    @ExcelColumn("note")
    var note: String? = null,

    @ExcelColumn("is_active")
    @BooleanLabel(trueLabel = "Hoạt động", falseLabel = "Không hoạt động")
    var activeStatus: String? = null,

    @ExcelColumn("is_deleted")
    @BooleanLabel(trueLabel = "Đã xóa", falseLabel = "Chưa xóa")
    var deletedStatus: String? = null,

    @ExcelColumn("status")
    @EnumLabel(enumClass = MembershipCardStatus::class, auto = true)
    var statusString: MembershipCardStatus? = null,

)
