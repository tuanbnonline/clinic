package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.utils.mapper.*
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class ExportPromotionProgramDTO(

    var index: Int? = 0,

    @ExcelColumn("id")
    var id: UUID? = null,

    @ExcelColumn("typeId")
    var typeId: UUID? = null,

    @ExcelColumn("typeName")
    var typeName: String? = null,

    @ExcelColumn("code")
    var code: String? = null,

    @ExcelColumn("name")
    var name: String? = null,

    @ExcelColumn("siteId")
    var siteId: UUID? = null,

    @ExcelColumn("siteName")
    var siteName: String? = null,

    // ===== DATE =====
    @ExcelColumn("effectiveDate")
    var effectiveDate: LocalDateTime? = null,

    @ExcelColumn("effectiveDate")
    @FormatDate
    var effectiveDateString: String? = null,

    @ExcelColumn("expireDate")
    var expireDate: LocalDateTime? = null,

    @ExcelColumn("expireDate")
    @FormatDate
    var expireDateString: String? = null,

    // ===== NUMBER =====
    @ExcelColumn("maxUsage")
    var maxUsage: Long? = null,

    @ExcelColumn("budget")
    var budget: BigDecimal? = null,

    @ExcelColumn("budget")
    @FormatNumber
    var budgetString: String? = null,

    // ===== BOOLEAN =====
    @ExcelColumn("onlyVoucher")
    var onlyVoucher: Boolean? = null,

    @ExcelColumn("onlyVoucher")
    @BooleanLabel(
        trueLabel = "Chỉ voucher",
        falseLabel = "Không"
    )
    var onlyVoucherLabel: String? = null,

    @ExcelColumn("onlyMembershipcard")
    var onlyMembershipcard: Boolean? = null,

    @ExcelColumn("onlyMembershipcard")
    @BooleanLabel(
        trueLabel = "Chỉ thẻ",
        falseLabel = "Không"
    )
    var onlyMembershipcardLabel: String? = null,

    @ExcelColumn("isActive")
    var isActive: Boolean? = null,

    @ExcelColumn("isActive")
    @BooleanLabel(
        trueLabel = "Hoạt động",
        falseLabel = "Không hoạt động",
        nullLabel = "Hoạt động"
    )
    var activeStatus: String? = null,

    @ExcelColumn("employeeId")
    var employeeId: UUID? = null,

    @ExcelColumn("description")
    var description: String? = null

)
