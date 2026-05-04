package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.utils.mapper.ExcelColumn
import vn.vietlife.utils.mapper.BooleanLabel
import java.util.UUID

class BaseCategoryExportDTO {

    var index: Int? = 0

    @ExcelColumn("id")
    var id: UUID? = null

    @ExcelColumn("code")
    var code: String? = null

    @ExcelColumn("name")
    var name: String? = null

    @ExcelColumn("description")
    var description: String? = null

    @ExcelColumn("isActive")
    var isActive: Boolean? = null

    @ExcelColumn("isActive")
    @BooleanLabel(
        trueLabel = "Hoạt động",
        falseLabel = "Không hoạt động",
        nullLabel = "Không xác định"
    )
    var activeLabel: String? = null

    @ExcelColumn("isDeleted")
    var isDeleted: Boolean? = null

    @ExcelColumn("isDeleted")
    @BooleanLabel(
        trueLabel = "Đã xóa",
        falseLabel = "Đang dùng"
    )
    var deletedLabel: String? = null

    @ExcelColumn("orderNum")
    var orderNum: Int? = null

    @ExcelColumn("isDefault")
    @BooleanLabel(
        trueLabel = "Có",
        falseLabel = "Không",
        nullLabel = "Không xác định"
    )
    var defaultLabel: String? = null

    @ExcelColumn("groupName")
    var groupName: String? = null

    @ExcelColumn("parentName")
    var parentName: String? = null
}